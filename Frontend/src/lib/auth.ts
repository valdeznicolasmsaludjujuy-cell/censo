export interface Session {
  email: string;
  apellidoNombre?: string;
  roles: string[];
  permisos: string[];
  mustChangePassword: boolean;
  token: string;
}

const STORAGE_KEY = "censo-session";

export function getSession(): Session | null {
  if (typeof window === "undefined") return null;
  const raw = window.localStorage.getItem(STORAGE_KEY);
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw) as Partial<Session>;
    if (!parsed.email || !parsed.token) return null;
    return {
      email: parsed.email,
      apellidoNombre: parsed.apellidoNombre ?? "",
      roles: Array.isArray(parsed.roles) ? parsed.roles : [],
      permisos: Array.isArray(parsed.permisos) ? parsed.permisos : [],
      mustChangePassword: parsed.mustChangePassword === true,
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
  email: string;
  apellidoNombre?: string;
  mustChangePassword: boolean;
  roles: string[];
  permisos: string[];
}

export async function signIn(email: string, password: string): Promise<Session> {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  const data = await parseResponse<AuthResponse>(response);
  if (!data.token) throw new Error("El servidor no devolvió un token");
  const session: Session = {
    email: data.email,
    apellidoNombre: data.apellidoNombre ?? "",
    roles: data.roles ?? [],
    permisos: data.permisos ?? [],
    mustChangePassword: data.mustChangePassword === true,
    token: data.token,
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
