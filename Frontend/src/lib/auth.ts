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
  username: string;
  apellidoNombre?: string;
  mustChangePassword: boolean;
  roles: string[];
  permisos: string[];
  idUdo?: number | null;
  udoDescripcion?: string | null;
  todasUdos?: boolean;
}

export async function signIn(username: string, password: string): Promise<Session> {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });
  const data = await parseResponse<AuthResponse>(response);
  if (!data.token) throw new Error("El servidor no devolvió un token");
  const session: Session = {
    username: data.username,
    apellidoNombre: data.apellidoNombre ?? "",
    roles: data.roles ?? [],
    permisos: data.permisos ?? [],
    mustChangePassword: data.mustChangePassword === true,
    idUdo: data.idUdo ?? null,
    udoDescripcion: data.udoDescripcion ?? null,
    todasUdos: data.todasUdos === true,
    token: data.token,
  };
  saveSession(session);
  return session;
}

export async function refreshSession(): Promise<Session | null> {
  const current = getSession();
  if (!current) return null;

  const response = await fetch(`${API_URL}/auth/me`, {
    headers: { Authorization: `Bearer ${current.token}` },
  });
  const data = await parseResponse<AuthResponse>(response);
  const session: Session = {
    ...current,
    username: data.username,
    apellidoNombre: data.apellidoNombre ?? "",
    roles: data.roles ?? [],
    permisos: data.permisos ?? [],
    mustChangePassword: data.mustChangePassword === true,
    idUdo: data.idUdo ?? null,
    udoDescripcion: data.udoDescripcion ?? null,
    todasUdos: data.todasUdos === true,
  };
  saveSession(session);
  return session;
}

export async function signOut(): Promise<void> {
  saveSession(null);
}

export async function changePassword(currentPassword: string, newPassword: string): Promise<void> {
  const token = getToken();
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
