import { useCallback, useEffect, useMemo, useState, type FormEvent, type ReactNode } from "react";
import {
  ArrowsClockwise,
  MagnifyingGlass,
  PencilSimple,
  Plus,
  Trash,
  ToggleLeft,
  ToggleRight,
} from "@phosphor-icons/react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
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
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import type {
  CatalogConfig,
  CatalogField,
  CatalogItem,
  FormValues,
  RawRecord,
  References,
} from "@/lib/catalogs";
import { compareSpanish, sortSelectOptions } from "@/lib/catalogs";
import { cn } from "@/lib/utils";

function errorMessage(e: unknown) {
  return e instanceof Error ? e.message : "Error inesperado";
}

function asString(value: unknown): string {
  return typeof value === "string"
    ? value
    : value === undefined || value === null
      ? ""
      : String(value);
}

function toRecord(value: unknown): RawRecord {
  return value !== null && typeof value === "object" ? (value as RawRecord) : {};
}

function searchValues(value: unknown): string[] {
  if (value === null || value === undefined) return [];
  if (typeof value === "string" || typeof value === "number" || typeof value === "boolean") {
    return [String(value)];
  }
  if (Array.isArray(value)) return value.flatMap(searchValues);
  if (typeof value === "object") {
    return Object.entries(value as RawRecord).flatMap(([key, nestedValue]) => [
      key,
      ...searchValues(nestedValue),
    ]);
  }
  return [];
}

function normalizeSearch(value: string): string {
  return value
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLocaleLowerCase("es");
}

function searchableText(item: CatalogItem): string {
  return normalizeSearch(
    [
      item.id,
      item.nombre,
      item.codigo,
      item.descripcion,
      item.estado ? "activo true" : "inactivo false",
      ...searchValues(item.raw),
    ].join(" "),
  );
}

function IconAction({
  label,
  onClick,
  danger,
  children,
}: {
  label: string;
  onClick: () => void | Promise<void>;
  danger?: boolean;
  children: ReactNode;
}) {
  return (
    <Button
      type="button"
      variant="ghost"
      size="icon"
      aria-label={label}
      title={label}
      onClick={onClick}
      className={cn(
        "h-8 w-8 rounded-lg border border-transparent text-muted-foreground transition hover:border-border hover:bg-accent hover:text-accent-foreground",
        danger && "hover:border-destructive/25 hover:bg-destructive/10 hover:text-destructive",
      )}
    >
      {children}
    </Button>
  );
}

function ListViewMessage({ children }: { children: ReactNode }) {
  return (
    <div className="rounded-xl border border-border bg-muted/40 px-4 py-10 text-center text-sm text-muted-foreground">
      {children}
    </div>
  );
}

function FieldControl({
  field,
  value,
  onChange,
}: {
  field: CatalogField;
  value: string | boolean | undefined;
  onChange: (name: string, value: string | boolean) => void;
}) {
  if (field.kind === "boolean") {
    return (
      <label className="flex items-center gap-2 rounded-xl border border-border bg-muted/40 px-3 py-3 text-sm text-foreground">
        <Checkbox
          checked={value === true}
          onCheckedChange={(checked) => onChange(field.name, checked === true)}
        />
        {field.label}
      </label>
    );
  }

  if (field.kind === "select") {
    return (
      <div className="space-y-1.5">
        <Label htmlFor={field.name}>
          {field.label}
          {field.required && <span className="ml-1 text-rose-300">*</span>}
        </Label>
        <Select value={asString(value)} onValueChange={(next) => onChange(field.name, next)}>
          <SelectTrigger id={field.name} className="border-input bg-background text-foreground">
            <SelectValue placeholder="Seleccionar" />
          </SelectTrigger>
          <SelectContent>
            {sortSelectOptions(field.options ?? []).map((option) => (
              <SelectItem key={option.value} value={option.value}>
                {option.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>
    );
  }

  return (
    <div className="space-y-1.5">
      <Label htmlFor={field.name}>
        {field.label}
        {field.required && <span className="ml-1 text-rose-300">*</span>}
      </Label>
      <Input
        id={field.name}
        required={field.required}
        placeholder={field.placeholder}
        value={asString(value)}
        onChange={(event) => onChange(field.name, event.target.value)}
        className="border-input bg-background text-foreground placeholder:text-muted-foreground"
      />
    </div>
  );
}

export function CatalogManager({
  config,
  references,
  onChanged,
}: {
  config: CatalogConfig;
  references: References;
  onChanged?: (() => Promise<void> | void) | undefined;
}) {
  const [items, setItems] = useState<CatalogItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<CatalogItem | null>(null);
  const [form, setForm] = useState<FormValues>(() => config.emptyForm());
  const [search, setSearch] = useState("");
  const [stateFilter, setStateFilter] = useState("all");
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await config.api.list();
      setItems(
        data
          .map((raw) => config.toItem(toRecord(raw)))
          .sort((a, b) => compareSpanish(a.nombre, b.nombre)),
      );
    } catch (e) {
      const message = errorMessage(e);
      setError(message);
      toast.error(message);
    } finally {
      setLoading(false);
    }
  }, [config]);

  useEffect(() => {
    load();
  }, [load]);

  const fields = useMemo(() => config.fields(references), [config, references]);
  const filteredItems = useMemo(() => {
    const query = normalizeSearch(search.trim());
    return items.filter((item) => {
      if (stateFilter === "active" && !item.estado) return false;
      if (stateFilter === "inactive" && item.estado) return false;
      return !query || searchableText(item).includes(query);
    });
  }, [items, search, stateFilter]);
  const pageCount = Math.max(1, Math.ceil(filteredItems.length / pageSize));
  const currentPage = Math.min(page, pageCount);
  const firstItem = filteredItems.length === 0 ? 0 : (currentPage - 1) * pageSize + 1;
  const lastItem = Math.min(currentPage * pageSize, filteredItems.length);
  const visibleItems = filteredItems.slice(firstItem - 1, lastItem);

  const changeField = (name: string, value: string | boolean) => {
    setForm((current) => ({ ...current, [name]: value }));
  };

  const openCreate = () => {
    setEditing(null);
    setForm(config.emptyForm());
    setOpen(true);
  };

  const openEdit = (item: CatalogItem) => {
    setEditing(item);
    setForm(config.toForm(item.raw));
    setOpen(true);
  };

  const notifyChanged = async () => {
    if (onChanged) await onChanged();
  };

  const save = async (event: FormEvent) => {
    event.preventDefault();
    const missingText = fields.find(
      (field) => field.required && field.kind === "text" && !asString(form[field.name]).trim(),
    );
    if (missingText) {
      toast.error(`El campo ${missingText.label} es obligatorio`);
      return;
    }
    const validationMessage = config.validate?.(form);
    if (validationMessage) {
      toast.error(validationMessage);
      return;
    }

    setSaving(true);
    try {
      const payload = config.serialize(form);
      if (editing) await config.api.update(editing.id, payload);
      else await config.api.create(payload);
      toast.success(editing ? `${config.singular} actualizada` : `${config.singular} agregada`);
      setOpen(false);
      await load();
      await notifyChanged();
    } catch (e) {
      toast.error(errorMessage(e));
    } finally {
      setSaving(false);
    }
  };

  const toggleState = async (item: CatalogItem) => {
    try {
      const payload = config.serialize({
        ...config.toForm(item.raw),
        estado: !item.estado,
      });
      await config.api.update(item.id, payload);
      toast.success(item.estado ? `${config.singular} desactivada` : `${config.singular} activada`);
      await load();
      await notifyChanged();
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  const remove = async (item: CatalogItem) => {
    if (!confirm(`¿Eliminar ${config.singular} "${item.nombre}"?`)) return;
    try {
      await config.api.remove(item.id);
      toast.success(`${config.singular} eliminada`);
      await load();
      await notifyChanged();
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  return (
    <section className="glass-panel rounded-2xl border border-border bg-card/90 p-5 sm:p-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <h2 className="text-xl font-semibold tracking-tight text-foreground">{config.label}</h2>
            <Badge className="border border-border bg-secondary text-secondary-foreground">
              {items.length} {items.length === 1 ? "registro" : "registros"}
            </Badge>
          </div>
          <p className="mt-1 text-sm text-muted-foreground">
            Se visualizan {items.length}{" "}
            {items.length === 1 ? "registro disponible" : "registros disponibles"}.
          </p>
          <p className="mt-2 text-xs text-muted-foreground">
            Los datos existentes se conservan al desactivar un elemento.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={load}
            className="border-border bg-background text-foreground hover:bg-accent hover:text-accent-foreground"
          >
            <ArrowsClockwise className="h-4 w-4" /> Actualizar
          </Button>
          <Button
            type="button"
            size="sm"
            onClick={openCreate}
            className="bg-brand-gradient text-slate-950 hover:opacity-90"
          >
            <Plus className="h-4 w-4" /> Agregar
          </Button>
        </div>
      </div>

      <div className="mt-6 grid gap-3 sm:grid-cols-[minmax(0,1fr)_180px_150px]">
        <div className="relative">
          <MagnifyingGlass
            className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
            aria-hidden="true"
          />
          <Input
            value={search}
            onChange={(event) => {
              setSearch(event.target.value);
              setPage(1);
            }}
            placeholder="Filtrar por cualquier campo..."
            aria-label={`Filtrar ${config.label} por cualquier campo`}
            className="border-input bg-background pl-9 text-foreground placeholder:text-muted-foreground"
          />
        </div>
        <Select
          value={stateFilter}
          onValueChange={(value) => {
            setStateFilter(value);
            setPage(1);
          }}
        >
          <SelectTrigger className="border-input bg-background text-foreground">
            <SelectValue aria-label="Filtrar por estado" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">Todos los estados</SelectItem>
            <SelectItem value="active">Activos</SelectItem>
            <SelectItem value="inactive">Inactivos</SelectItem>
          </SelectContent>
        </Select>
        <Select
          value={String(pageSize)}
          onValueChange={(value) => {
            setPageSize(Number(value));
            setPage(1);
          }}
        >
          <SelectTrigger className="border-input bg-background text-foreground">
            <SelectValue aria-label="Registros por página" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="10">10 por página</SelectItem>
            <SelectItem value="25">25 por página</SelectItem>
            <SelectItem value="50">50 por página</SelectItem>
          </SelectContent>
        </Select>
      </div>

      <p className="mt-3 text-xs text-muted-foreground" aria-live="polite">
        {filteredItems.length === items.length
          ? `${items.length} registros`
          : `${filteredItems.length} de ${items.length} registros coinciden con el filtro`}
      </p>

      <div className="mt-6 space-y-2">
        {loading ? (
          <ListViewMessage>Cargando registros...</ListViewMessage>
        ) : error ? (
          <ListViewMessage>
            <div className="space-y-3">
              <p>No fue posible cargar los registros.</p>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={load}
                className="border-border bg-background text-foreground"
              >
                Reintentar
              </Button>
            </div>
          </ListViewMessage>
        ) : filteredItems.length === 0 ? (
          <ListViewMessage>
            {items.length === 0
              ? "No hay registros para este catálogo."
              : "No hay registros que coincidan con los filtros."}
          </ListViewMessage>
        ) : (
          visibleItems.map((item) => (
            <div
              key={item.id}
              className="flex flex-col gap-4 rounded-xl border border-border bg-card p-4 transition hover:border-primary/25 hover:bg-accent/40 sm:flex-row sm:items-center sm:justify-between"
            >
              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <p className="truncate text-sm font-semibold text-foreground">{item.nombre}</p>
                  <Badge
                    className={cn(
                      "border px-2 py-0.5 text-[10px]",
                      item.estado
                        ? "border-success/25 bg-success/10 text-success"
                        : "border-border bg-muted text-muted-foreground",
                    )}
                  >
                    {item.estado ? "Activo" : "Inactivo"}
                  </Badge>
                </div>
                <p className="mt-1 truncate text-xs text-muted-foreground">
                  {item.codigo !== "-" && (
                    <span className="font-mono text-foreground">{item.codigo}</span>
                  )}
                  {item.codigo !== "-" && item.descripcion !== "-" && (
                    <span className="mx-2 text-muted-foreground">•</span>
                  )}
                  {item.descripcion !== "-" && <span>{item.descripcion}</span>}
                </p>
              </div>
              <div className="flex shrink-0 items-center justify-end gap-1">
                <IconAction label="Editar" onClick={() => openEdit(item)}>
                  <PencilSimple className="h-4 w-4" />
                </IconAction>
                <IconAction
                  label={item.estado ? "Desactivar" : "Activar"}
                  onClick={() => toggleState(item)}
                >
                  {item.estado ? (
                    <ToggleRight className="h-4 w-4 text-success" />
                  ) : (
                    <ToggleLeft className="h-4 w-4" />
                  )}
                </IconAction>
                <IconAction label="Eliminar" danger onClick={() => remove(item)}>
                  <Trash className="h-4 w-4" />
                </IconAction>
              </div>
            </div>
          ))
        )}
      </div>

      {!loading && !error && filteredItems.length > 0 && (
        <div className="mt-5 flex flex-wrap items-center justify-between gap-3 border-t border-border pt-4">
          <p className="text-xs text-muted-foreground" aria-live="polite">
            Mostrando {firstItem}–{lastItem} de {filteredItems.length}
          </p>
          <div className="flex items-center gap-2">
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={currentPage <= 1}
              onClick={() => setPage(currentPage - 1)}
              className="border-border bg-background text-foreground hover:bg-accent disabled:opacity-40"
            >
              Anterior
            </Button>
            <span className="min-w-20 text-center text-xs text-muted-foreground">
              Página {currentPage} de {pageCount}
            </span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={currentPage >= pageCount}
              onClick={() => setPage(currentPage + 1)}
              className="border-border bg-background text-foreground hover:bg-accent disabled:opacity-40"
            >
              Siguiente
            </Button>
          </div>
        </div>
      )}

      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent className="w-[calc(100vw-2rem)] max-w-2xl border-border text-card-foreground">
          <DialogHeader>
            <DialogTitle>
              {editing ? `Editar ${config.singular}` : `Agregar ${config.singular}`}
            </DialogTitle>
          </DialogHeader>
          <form onSubmit={save} className="space-y-4">
            {fields.map((field) => (
              <FieldControl
                key={field.name}
                field={field}
                value={form[field.name]}
                onChange={changeField}
              />
            ))}
            <DialogFooter className="gap-2">
              <Button
                type="button"
                variant="outline"
                onClick={() => setOpen(false)}
                className="border-border bg-transparent text-foreground hover:bg-accent"
              >
                Cancelar
              </Button>
              <Button type="submit" disabled={saving} className="bg-brand-gradient text-slate-950">
                {saving ? "Guardando..." : "Guardar"}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </section>
  );
}

export function CatalogWorkspace({
  configs,
  selectedKey,
  onSelect,
  references,
  onChanged,
}: {
  configs: CatalogConfig[];
  selectedKey: string;
  onSelect: (key: string) => void;
  references: References;
  onChanged?: (() => Promise<void> | void) | undefined;
}) {
  const selected = configs.find((config) => config.key === selectedKey) ?? configs[0];

  return (
    <div className="grid gap-5 lg:grid-cols-[260px_minmax(0,1fr)]">
      <aside className="glass-panel h-fit self-start rounded-2xl border border-border bg-card/90 p-4 lg:sticky lg:top-4">
        <p className="text-[10px] font-semibold uppercase tracking-[0.18em] text-primary">
          Catálogos
        </p>
        <h2 className="mt-1.5 text-base font-semibold text-foreground">Datos a gestionar</h2>
        <p className="mt-1 text-xs text-muted-foreground">Seleccioná un grupo de datos</p>
        <nav className="mt-5 space-y-1">
          {configs.map((config) => {
            const active = config.key === selected?.key;
            return (
              <button
                key={config.key}
                type="button"
                onClick={() => onSelect(config.key)}
                className={cn(
                  "flex w-full items-center justify-between gap-2 rounded-xl border px-3 py-2.5 text-left text-sm transition",
                  active
                    ? "border-primary/25 bg-primary/10 text-primary"
                    : "border-transparent text-muted-foreground hover:border-border hover:bg-accent hover:text-accent-foreground",
                )}
              >
                <span>{config.label}</span>
                {active && <span className="h-1.5 w-1.5 rounded-full bg-primary" />}
              </button>
            );
          })}
        </nav>
      </aside>

      {selected && (
        <CatalogManager
          key={selected.key}
          config={selected}
          references={references}
          onChanged={onChanged}
        />
      )}
    </div>
  );
}
