import { useCallback, useEffect, useMemo, useState } from "react";
import { ArrowClockwise, CheckCircle, MagnifyingGlass } from "@phosphor-icons/react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { compareSpanish } from "@/lib/catalogs";
import { personasApi, type Legajo, type Persona } from "@/lib/api";

type ControlledRow = { legajo: Legajo; persona: Persona };

function getLatestLegajos(legajos: Legajo[]): Legajo[] {
  const byPerson = new Map<number, Legajo>();
  for (const legajo of legajos) {
    const personId = legajo.persona.idPersona;
    const current = byPerson.get(personId);
    if (!current || legajo.idLegajo > current.idLegajo) byPerson.set(personId, legajo);
  }
  return [...byPerson.values()];
}

function udoLabel(legajo: Legajo): string {
  const udo = legajo.udo;
  if (!udo) return "-";
  return [udo.codigo, udo.descripcion].filter(Boolean).join(" - ") || `UDO ${udo.idUdo}`;
}

export function ControlledDataPage() {
  const [personas, setPersonas] = useState<Persona[]>([]);
  const [legajos, setLegajos] = useState<Legajo[]>([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [personasData, legajosData] = await Promise.all([
        personasApi.list(),
        personasApi.listLegajos(),
      ]);
      setPersonas(personasData);
      setLegajos(legajosData);
    } catch (loadError) {
      const message =
        loadError instanceof Error ? loadError.message : "No se pudieron cargar los datos";
      setError(message);
      toast.error(message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const rows = useMemo(() => {
    const peopleById = new Map(personas.map((persona) => [persona.idPersona, persona]));
    const search = query.trim().toLocaleLowerCase("es-AR");
    const controlledRows: ControlledRow[] = [];

    for (const legajo of getLatestLegajos(legajos)) {
      if (!legajo.controlado) continue;
      const persona = peopleById.get(legajo.persona.idPersona);
      if (!persona) continue;
      const udo = udoLabel(legajo);
      const searchable = [
        persona.apellidoNombre,
        persona.dni,
        udo,
        legajo.secretaria?.nombre,
        legajo.direccion?.nombre,
        legajo.unidad?.nombre,
        legajo.sector?.nombre,
        legajo.funcion?.descripcion,
      ]
        .filter(Boolean)
        .join(" ")
        .toLocaleLowerCase("es-AR");
      if (!search || searchable.includes(search)) controlledRows.push({ legajo, persona });
    }

    return controlledRows.sort((a, b) =>
      compareSpanish(a.persona.apellidoNombre, b.persona.apellidoNombre),
    );
  }, [legajos, personas, query]);

  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-7xl space-y-6">
        <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
              Planilla
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight">Datos controlados</h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Consulta de legajos controlados y su estructura organizativa.
            </p>
          </div>
          <Button type="button" variant="outline" onClick={() => void load()} disabled={loading}>
            <ArrowClockwise className={`mr-2 size-4 ${loading ? "animate-spin" : ""}`} />
            Actualizar datos
          </Button>
        </header>

        {error && (
          <div
            role="alert"
            className="flex flex-col gap-3 rounded-xl border border-destructive/30 bg-destructive/5 p-4 text-sm sm:flex-row sm:items-center sm:justify-between"
          >
            <span>No se pudieron consultar las APIs de personas y legajos: {error}</span>
            <Button type="button" variant="outline" onClick={() => void load()} disabled={loading}>
              Reintentar
            </Button>
          </div>
        )}

        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <CheckCircle className="size-4 text-emerald-500" aria-hidden="true" />
            <span>
              {loading
                ? "Cargando..."
                : `${rows.length.toLocaleString("es-AR")} legajos controlados`}
            </span>
          </div>
          <div className="relative w-full sm:max-w-sm">
            <MagnifyingGlass className="absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="pl-9"
              placeholder="Buscar por persona, DNI, UDO o función..."
              value={query}
              onChange={(event) => setQuery(event.target.value)}
            />
          </div>
        </div>

        <div className="glass-panel overflow-x-auto rounded-2xl border border-border/60">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>UDO presupuestaria</TableHead>
                <TableHead>Apellido y nombre</TableHead>
                <TableHead>DNI</TableHead>
                <TableHead>Secretaría</TableHead>
                <TableHead>Dirección</TableHead>
                <TableHead>Unidad organizativa</TableHead>
                <TableHead>Sector</TableHead>
                <TableHead>Función</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {loading ? (
                <TableRow>
                  <TableCell colSpan={8} className="py-8 text-center text-muted-foreground">
                    Cargando...
                  </TableCell>
                </TableRow>
              ) : rows.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={8} className="py-8 text-center text-muted-foreground">
                    {error ? "No se pudieron cargar los datos." : "No hay legajos controlados."}
                  </TableCell>
                </TableRow>
              ) : (
                rows.map(({ legajo, persona }) => (
                  <TableRow key={legajo.idLegajo}>
                    <TableCell className="max-w-[220px] truncate">{udoLabel(legajo)}</TableCell>
                    <TableCell className="font-medium">{persona.apellidoNombre}</TableCell>
                    <TableCell>{persona.dni || "-"}</TableCell>
                    <TableCell>{legajo.secretaria?.nombre || "-"}</TableCell>
                    <TableCell>{legajo.direccion?.nombre || "-"}</TableCell>
                    <TableCell>{legajo.unidad?.nombre || "-"}</TableCell>
                    <TableCell>{legajo.sector?.nombre || "-"}</TableCell>
                    <TableCell>{legajo.funcion?.descripcion || "-"}</TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </div>
      </div>
    </div>
  );
}
