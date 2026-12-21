import { createFileRoute, redirect } from "@tanstack/react-router";
import { useEffect, useState, type FormEvent } from "react";
import { PencilSimple, Plus, Trash } from "@phosphor-icons/react";
import { toast } from "sonner";
import {
  adminApi,
  ApiError,
  udosApi,
  type Rol,
  type Udo,
  type Usuario,
  type UsuarioRequest,
} from "@/lib/api";
import { getSession, isAdmin } from "@/lib/auth";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";

export const Route = createFileRoute("/_authenticated/usuarios")({
  beforeLoad: () => {
    const session = getSession();
    if (!session) throw redirect({ to: "/auth" });
    if (!isAdmin(session)) throw redirect({ to: "/planilla" });
  },
  head: () => ({ meta: [{ title: "Usuarios — Gestión de Personal" }] }),
  component: UsuariosPage,
});

const emptyForm: UsuarioRequest = {
  username: "",
  apellidoNombre: "",
  password: "",
  enabled: true,
  mustChangePassword: true,
  roles: ["USUARIO"],
};

function UsuariosPage() {
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [roles, setRoles] = useState<Rol[]>([]);
  const [udos, setUdos] = useState<Udo[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [editing, setEditing] = useState<Usuario | null>(null);
  const [form, setForm] = useState<UsuarioRequest>(emptyForm);

  async function load() {
    setLoading(true);
    try {
      const [us, rs, udoList] = await Promise.all([
        adminApi.usuarios.list(),
        adminApi.roles.list(),
        udosApi.list(),
      ]);
      setUsuarios(us);
      setRoles(rs);
      setUdos(udoList);
    } catch (e) {
      toast.error(e instanceof Error ? e.message : "No se pudieron cargar usuarios");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  function openCreate() {
    setEditing(null);
    setForm(emptyForm);
    setOpen(true);
  }

  function openEdit(u: Usuario) {
    setEditing(u);
    setForm({
      username: u.username,
      apellidoNombre: u.apellidoNombre || "",
      password: "",
      enabled: u.enabled,
      mustChangePassword: u.mustChangePassword,
      idUdo: u.idUdo ?? undefined,
      todasUdos: u.todasUdos,
      roles: u.roles.length ? u.roles : ["USUARIO"],
    });
    setOpen(true);
  }

  function toggleRole(codigo: string, checked: boolean) {
    setForm((f) => {
      const next = checked ? [...f.roles, codigo] : f.roles.filter((r) => r !== codigo);
      return { ...f, roles: next };
    });
  }

  function changeUdoScope(value: string) {
    setForm((current) => ({
      ...current,
      idUdo: value === "none" || value === "all" ? undefined : Number(value),
      todasUdos: current.roles.includes("ADMIN") || value === "all",
    }));
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (form.roles.length === 0) {
      toast.error("Seleccioná al menos un rol");
      return;
    }
    if (!editing && !form.password) {
      toast.error("La contraseña es obligatoria al crear");
      return;
    }
    setSaving(true);
    try {
      const payload: UsuarioRequest = { ...form, password: form.password || undefined };
      if (editing) {
        await adminApi.usuarios.update(editing.idUsuario, payload);
        toast.success("Usuario actualizado");
      } else {
        await adminApi.usuarios.create(payload);
        toast.success("Usuario creado");
      }
      setOpen(false);
      await load();
    } catch (e) {
      if (e instanceof ApiError && e.campos) {
        toast.error(Object.values(e.campos).join(". "));
      } else {
        toast.error(e instanceof Error ? e.message : "No se pudo guardar");
      }
    } finally {
      setSaving(false);
    }
  }

  async function onDelete(u: Usuario) {
    if (!confirm(`¿Eliminar usuario ${u.username}?`)) return;
    try {
      await adminApi.usuarios.remove(u.idUsuario);
      toast.success("Usuario eliminado");
      await load();
    } catch (e) {
      toast.error(e instanceof Error ? e.message : "No se pudo eliminar");
    }
  }

  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-6xl">
        <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
              Administración
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight">Usuarios</h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Gestión de cuentas, roles y acceso.
            </p>
          </div>
          <Button onClick={openCreate}>
            <Plus className="h-4 w-4" /> Nuevo usuario
          </Button>
        </div>

        <div className="glass-panel overflow-hidden rounded-2xl border border-border/60">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Nombre</TableHead>
                <TableHead>Nombre de usuario</TableHead>
                <TableHead>Roles</TableHead>
                <TableHead>UDO</TableHead>
                <TableHead>Estado</TableHead>
                <TableHead className="w-24 text-right">Acciones</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {loading ? (
                <TableRow>
                  <TableCell colSpan={6} className="py-8 text-center text-muted-foreground">
                    Cargando...
                  </TableCell>
                </TableRow>
              ) : usuarios.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} className="py-8 text-center text-muted-foreground">
                    Sin usuarios
                  </TableCell>
                </TableRow>
              ) : (
                usuarios.map((u) => (
                  <TableRow key={u.idUsuario}>
                    <TableCell className="font-medium">{u.apellidoNombre || "-"}</TableCell>
                    <TableCell>{u.username}</TableCell>
                    <TableCell>{u.roles.join(", ")}</TableCell>
                    <TableCell>
                      {u.roles.includes("ADMIN")
                        ? `Todas${u.udoDescripcion ? ` · asignada: ${u.udoDescripcion}` : ""}`
                        : u.todasUdos
                          ? "Todas"
                          : u.udoDescripcion || "Sin UDO"}
                    </TableCell>
                    <TableCell>
                      <span className={u.enabled ? "text-emerald-600" : "text-muted-foreground"}>
                        {u.enabled ? "Activo" : "Inactivo"}
                      </span>
                      {u.mustChangePassword && (
                        <span className="ml-2 text-xs text-amber-600">cambiar pass</span>
                      )}
                    </TableCell>
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-1">
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => openEdit(u)}
                          aria-label="Editar"
                        >
                          <PencilSimple className="h-4 w-4" />
                        </Button>
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => onDelete(u)}
                          aria-label="Eliminar"
                        >
                          <Trash className="h-4 w-4 text-destructive" />
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </div>

        <Dialog open={open} onOpenChange={setOpen}>
          <DialogContent className="sm:max-w-lg">
            <DialogHeader>
              <DialogTitle>{editing ? "Editar usuario" : "Nuevo usuario"}</DialogTitle>
            </DialogHeader>
            <form onSubmit={onSubmit} className="space-y-4">
              <div className="space-y-1.5">
                <Label htmlFor="u-nombre">Apellido y nombre</Label>
                <Input
                  id="u-nombre"
                  required
                  value={form.apellidoNombre}
                  onChange={(e) => setForm({ ...form, apellidoNombre: e.target.value })}
                />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="u-username">Nombre de usuario</Label>
                <Input
                  id="u-username"
                  type="text"
                  required
                  minLength={3}
                  maxLength={50}
                  autoComplete="username"
                  pattern={"[A-Za-z0-9._\\-]+"}
                  value={form.username}
                  onChange={(e) => setForm({ ...form, username: e.target.value })}
                />
                <p className="text-xs text-muted-foreground">
                  Usá entre 3 y 50 letras, números, puntos, guiones o guiones bajos.
                </p>
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="u-pass">
                  {editing ? "Nueva contraseña (opcional)" : "Contraseña"}
                </Label>
                <Input
                  id="u-pass"
                  type="password"
                  minLength={8}
                  required={!editing}
                  value={form.password || ""}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="u-udo">Alcance de UDO</Label>
                <select
                  id="u-udo"
                  className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
                  value={form.idUdo ? String(form.idUdo) : form.todasUdos ? "all" : "none"}
                  onChange={(e) => changeUdoScope(e.target.value)}
                >
                  <option value="none">Sin UDO</option>
                  <option value="all">Todas las UDO</option>
                  {udos.map((udo) => (
                    <option key={udo.idUdo} value={udo.idUdo}>
                      {udo.codigo} — {udo.descripcion}
                    </option>
                  ))}
                </select>
                <p className="text-xs text-muted-foreground">
                  {form.roles.includes("ADMIN")
                    ? "Los administradores mantienen acceso a todas las UDO. La selección indica la UDO asignada como referencia."
                    : "Sin UDO no permite consultar personas. Elegí una UDO para limitar el acceso."}
                </p>
              </div>
              <div className="space-y-2">
                <Label>Roles</Label>

                <div className="flex flex-wrap gap-4 rounded-xl border p-3">
                  {roles.map((r) => (
                    <label key={r.codigo} className="flex items-center gap-2 text-sm">
                      <Checkbox
                        checked={form.roles.includes(r.codigo)}
                        onCheckedChange={(c) => toggleRole(r.codigo, c === true)}
                      />
                      <span>{r.nombre}</span>
                      <span className="text-xs text-muted-foreground">({r.codigo})</span>
                    </label>
                  ))}
                </div>
              </div>
              <div className="flex gap-6">
                <label className="flex items-center gap-2 text-sm">
                  <Checkbox
                    checked={form.enabled}
                    onCheckedChange={(c) => setForm({ ...form, enabled: c === true })}
                  />
                  Activo
                </label>
                <label className="flex items-center gap-2 text-sm">
                  <Checkbox
                    checked={form.mustChangePassword}
                    onCheckedChange={(c) => setForm({ ...form, mustChangePassword: c === true })}
                  />
                  Debe cambiar contraseña
                </label>
              </div>
              <DialogFooter>
                <Button type="button" variant="outline" onClick={() => setOpen(false)}>
                  Cancelar
                </Button>
                <Button type="submit" disabled={saving}>
                  {saving ? "Guardando..." : "Guardar"}
                </Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>
    </div>
  );
}
