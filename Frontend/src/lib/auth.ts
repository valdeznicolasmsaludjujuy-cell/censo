import { useEffect, useState } from "react";

const SESSION_EVENT = "censo-session-updated";

export interface Session {
  username: string;
  apellidoNombre?: string;
  roles: string[];
  permisos: string[];
  mustChangePassword: boolean;
  idUdo?: number | null;
  udoDescripcion?: string | null;
  todasUdos: boolean;
  token: string;
  refreshToken: string | null;
}

const STORAGE_KEY = "censo-session";

export function getSession(): Session | null {
  if (typeof window === "undefined") return null;
  const raw = window.localStorage.getItem(STORAGE_KEY);
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw) as Partial<Session>;
    if (!parsed.username || !parsed.token) return null;
    return {
      username: parsed.username,
      apellidoNombre: parsed.apellidoNombre ?? "",
      roles: Array.isArray(parsed.roles) ? parsed.roles : [],
      permisos: Array.isArray(parsed.permisos) ? parsed.permisos : [],
      mustChangePassword: parsed.mustChangePassword === true,
      idUdo: typeof parsed.idUdo === "number" ? parsed.idUdo : null,
      udoDescripcion: typeof parsed.udoDescripcion === "string" ? parsed.udoDescripcion : null,
      todasUdos: parsed.todasUdos === true,
      token: parsed.token,
      refreshToken: typeof parsed.refreshToken === "string" ? parsed.refreshToken : null,
    };
  } catch {
    return null;
  }
}

export function getToken(): string | null {
  return getSession()?.token ?? null;
}

function saveSession(session: Session | null) {
  if (typeof window === "undefined") return;
  if (session) window.localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
  else window.localStorage.removeItem(STORAGE_KEY);
  window.dispatchEvent(new Event(SESSION_EVENT));
}

export function useSession(): Session | null {
  const [session, setSession] = useState<Session | null>(() => getSession());
  useEffect(() => {
    const update = () => setSession(getSession());
    window.addEventListener(SESSION_EVENT, update);
    window.addEventListener("storage", update);
    return () => {
      window.removeEventListener(SESSION_EVENT, update);
      window.removeEventListener("storage", update);
    };
  }, []);
  return session;
}

const API_URL = import.meta.env["VITE_API_URL"] ?? "http://localhost:8080/api";

async function parseResponse<T>(response: Response): Promise<T> {
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(
      (data as { mensaje?: string } | null)?.mensaje ?? "Error inesperado del servidor",
    );
  }
  return data as T;
}

interface AuthResponse {
  token: string | null;
  refreshToken: string | null;
  username: string;
  apellidoNombre?: string;
  mustChangePassword: boolean;
  roles: string[];
  permisos: string[];
  idUdo?: number | null;
  udoDescripcion?: string | null;
  todasUdos?: boolean;
}

function toSession(data: AuthResponse, current?: Session | null): Session {
  return {
    username: data.username ?? current?.username ?? "",
    apellidoNombre: data.apellidoNombre ?? current?.apellidoNombre ?? "",
    roles: Array.isArray(data.roles) ? data.roles : (current?.roles ?? []),
    permisos: Array.isArray(data.permisos) ? data.permisos : (current?.permisos ?? []),
    mustChangePassword: data.mustChangePassword === true,
    idUdo: typeof data.idUdo === "number" ? data.idUdo : null,
    udoDescripcion: typeof data.udoDescripcion === "string" ? data.udoDescripcion : null,
    todasUdos: data.todasUdos === true,
    token: data.token ?? current?.token ?? "",
    refreshToken: data.refreshToken ?? current?.refreshToken ?? null,
  };
}

function tokenExpiresAt(token: string): number | null {
  try {
    const part = token.split(".")[1];
    if (!part) return null;
    const normalized = part.replace(/-/g, "+").replace(/_/g, "/");
    const payload = JSON.parse(atob(normalized)) as { exp?: number };
    return typeof payload.exp === "number" ? payload.exp * 1000 : null;
  } catch {
    return null;
  }
}

let refreshInFlight: Promise<Session | null> | null = null;

async function performRefresh(current: Session): Promise<Session | null> {
  if (!current.refreshToken) return null;
  try {
    const response = await fetch(`${API_URL}/auth/refresh`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ refreshToken: current.refreshToken }),
    });
    if (!response.ok) return null;
    const data = await parseResponse<AuthResponse>(response);
    const session = toSession(data, current);
    if (!session.token || !session.refreshToken) return null;
    saveSession(session);
    return session;
  } catch {
    return null;
  }
}

/**
 * Renueva access/refresh tokens de forma silenciosa.
 * force=true se usa después de un 401 o antes de una operación crítica.
 * Devuelve null cuando la sesión ya no se puede recuperar.
 */
export function renewSession(force = false): Promise<Session | null> {
  const current = getSession();
  if (!current) return Promise.resolve(null);

  if (!force) {
    const expiresAt = tokenExpiresAt(current.token);
    const now = Date.now();
    // Mientras el token siga vigente se usa tal cual, aunque queden pocos minutos.
    // Nunca cerramos la sesión sólo por no tener refresh token.
    if (expiresAt !== null && expiresAt > now) {
      return Promise.resolve(current);
    }
    // Vencido y sin refresh token: no hay forma de recuperarlo.
    if (!current.refreshToken) return Promise.resolve(null);
  }

  if (!refreshInFlight) {
    refreshInFlight = performRefresh(current).finally(() => {
      refreshInFlight = null;
    });
  }
  return refreshInFlight;
}

export async function signIn(username: string, password: string): Promise<Session> {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });
  const data = await parseResponse<AuthResponse>(response);
  if (!data.token) throw new Error("El servidor no devolvió un token");
  const session = toSession(data);
  saveSession(session);
  return session;
}

export async function refreshSession(): Promise<Session | null> {
  const session = await renewSession(false);
  if (session) return session;
  throw new Error("La sesión venció. Ingresá nuevamente.");
}

export async function signOut(): Promise<void> {
  saveSession(null);
}

export async function changePassword(currentPassword: string, newPassword: string): Promise<void> {
  const session = await renewSession(false);
  const token = session?.token ?? getToken();
  const response = await fetch(`${API_URL}/auth/change-password`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: JSON.stringify({ currentPassword, newPassword }),
  });
  await parseResponse<unknown>(response);
  const current = getSession();
  if (current) saveSession({ ...current, mustChangePassword: false });
}

export function isAdmin(session: Session | null): boolean {
  return session?.roles.includes("ADMIN") ?? false;
}

export function hasPermiso(session: Session | null, permiso: string): boolean {
  return session?.permisos.includes(permiso) ?? false;
}
