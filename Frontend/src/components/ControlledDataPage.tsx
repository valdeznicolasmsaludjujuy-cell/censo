import { useEffect, useMemo, useState } from "react";
import {
  ArrowClockwise,
  CheckCircle,
  DownloadSimple,
  Eye,
  MagnifyingGlass,
} from "@phosphor-icons/react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { compareSpanish } from "@/lib/catalogs";
import { personasApi, type Legajo, type NovedadResponse, type Persona } from "@/lib/api";
import { formatIsoDate } from "@/lib/utils";
import { useRegistryData } from "@/lib/useRegistryData";
import { exportExcel, exportPdf } from "@/lib/exportReports";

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

function displayValue(value?: string | number | null): string {
  if (value === null || value === undefined || value === "") return "-";
  return String(value);
}

function formatDateTime(value?: string | null): string {
  if (!value) return "-";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString("es-AR");
}

export function ControlledDataPage() {
  const { personas, legajos, loading, refreshing, error, refresh } = useRegistryData();
  const [query, setQuery] = useState("");
  const [selectedRow, setSelectedRow] = useState<ControlledRow | null>(null);
  const [novedades, setNovedades] = useState<NovedadResponse[]>([]);
  const [loadingNovedades, setLoadingNovedades] = useState(false);
  const [novedadesError, setNovedadesError] = useState<string | null>(null);
  const [exporting, setExporting] = useState<"excel" | "pdf" | null>(null);

  useEffect(() => {
    if (!selectedRow) return;
    let active = true;
    setNovedades([]);
    setNovedadesError(null);
    setLoadingNovedades(true);
    personasApi
      .listNovedades(selectedRow.persona.idPersona)
      .then((items) => {
        if (active) setNovedades(items);
      })
      .catch((loadError: unknown) => {
        if (active) {
          setNovedadesError(
            loadError instanceof Error ? loadError.message : "No se pudieron cargar las novedades",
          );
        }
      })
      .finally(() => {
        if (active) setLoadingNovedades(false);
      });
    return () => {
      active = false;
    };
  }, [selectedRow]);

  async function load() {
    try {
      await refresh();
    } catch (loadError) {
      const message =
        loadError instanceof Error ? loadError.message : "No se pudieron cargar los datos";
      toast.error(message);
    }
  }

  async function downloadReport(format: "excel" | "pdf") {
    if (rows.length === 0) {
      toast.error("No hay registros controlados para exportar");
      return;
    }

    setExporting(format);
    try {
      const reportPersonas = rows.map(({ persona }) => persona);
      const reportLegajos = rows.map(({ legajo }) => legajo);
      if (format === "excel") await exportExcel(reportPersonas, reportLegajos);
      else await exportPdf(reportPersonas, reportLegajos);
      toast.success(format === "excel" ? "Reporte Excel descargado" : "Reporte PDF descargado");
    } catch (exportError) {
      toast.error(
        exportError instanceof Error ? exportError.message : "No se pudo generar el reporte",
      );
    } finally {
      setExporting(null);
    }
  }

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
        legajo.udoAnterior?.codigo,
        legajo.udoAnterior?.descripcion,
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
          <div className="flex flex-wrap gap-2">
            <Button
              type="button"
              variant="outline"
              onClick={() => void downloadReport("excel")}
              disabled={loading || rows.length === 0 || exporting !== null}
            >
              <DownloadSimple className="mr-2 size-4" />
              {exporting === "excel" ? "Generando Excel..." : "Descargar Excel"}
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={() => void downloadReport("pdf")}
              disabled={loading || rows.length === 0 || exporting !== null}
            >
              <DownloadSimple className="mr-2 size-4" />
              {exporting === "pdf" ? "Generando PDF..." : "Descargar PDF"}
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={() => void load()}
              disabled={refreshing}
            >
              <ArrowClockwise className={`mr-2 size-4 ${refreshing ? "animate-spin" : ""}`} />
              Actualizar datos
            </Button>
          </div>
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
                <TableHead className="w-16 text-right">Ver</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {loading ? (
                <TableRow>
                  <TableCell colSpan={9} className="py-8 text-center text-muted-foreground">
                    Cargando...
                  </TableCell>
                </TableRow>
              ) : rows.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={9} className="py-8 text-center text-muted-foreground">
                    {error ? "No se pudieron cargar los datos." : "No hay legajos controlados."}
                  </TableCell>
                </TableRow>
              ) : (
                rows.map((row) => {
                  const { legajo, persona } = row;
                  return (
                    <TableRow key={legajo.idLegajo}>
                      <TableCell className="max-w-[220px]">
                        <p className="truncate">{udoLabel(legajo)}</p>
                        {legajo.udoAnterior && (
                          <p className="truncate text-xs text-muted-foreground">
                            Procedencia:{" "}
                            {[legajo.udoAnterior.codigo, legajo.udoAnterior.descripcion]
                              .filter(Boolean)
                              .join(" - ")}
                          </p>
                        )}
                      </TableCell>
                      <TableCell className="font-medium">{persona.apellidoNombre}</TableCell>
                      <TableCell>{persona.dni || "-"}</TableCell>
                      <TableCell>{legajo.secretaria?.nombre || "-"}</TableCell>
                      <TableCell>{legajo.direccion?.nombre || "-"}</TableCell>
                      <TableCell>{legajo.unidad?.nombre || "-"}</TableCell>
                      <TableCell>{legajo.sector?.nombre || "-"}</TableCell>
                      <TableCell>{legajo.funcion?.descripcion || "-"}</TableCell>
                      <TableCell className="text-right">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon"
                          aria-label={`Ver datos de ${persona.apellidoNombre}`}
                          onClick={() => setSelectedRow(row)}
                        >
                          <Eye className="size-4" aria-hidden="true" />
                        </Button>
                      </TableCell>
                    </TableRow>
                  );
                })
              )}
            </TableBody>
          </Table>
        </div>

        <Dialog
          open={selectedRow !== null}
          onOpenChange={(open) => {
            if (!open) setSelectedRow(null);
          }}
        >
          <DialogContent className="max-h-[85vh] max-w-3xl overflow-y-auto">
            {selectedRow && (
              <>
                <DialogHeader>
                  <DialogTitle>{selectedRow.persona.apellidoNombre}</DialogTitle>
                  <DialogDescription>
                    Datos cargados de la persona y su legajo. Esta vista es de solo lectura.
                  </DialogDescription>
                </DialogHeader>

                <section className="space-y-3">
                  <h2 className="text-sm font-semibold">Datos personales</h2>
                  <div className="grid gap-3 sm:grid-cols-2">
                    {[
                      ["ID de persona", displayValue(selectedRow.persona.idPersona)],
                      ["DNI", displayValue(selectedRow.persona.dni)],
                      ["CUIL", displayValue(selectedRow.persona.cuil)],
                      ["Sexo", displayValue(selectedRow.persona.sexo)],
                      ["Fecha de nacimiento", formatIsoDate(selectedRow.persona.fechaNacimiento)],
                      ["Título", displayValue(selectedRow.persona.titulo)],
                    ].map(([label, value]) => (
                      <div key={label} className="rounded-lg border border-border/60 p-3">
                        <p className="text-xs text-muted-foreground">{label}</p>
                        <p className="mt-1 break-words text-sm font-medium">{value}</p>
                      </div>
                    ))}
                  </div>
                </section>

                <section className="space-y-3 border-t border-border/60 pt-4">
                  <h2 className="text-sm font-semibold">Datos del legajo</h2>
                  <div className="grid gap-3 sm:grid-cols-2">
                    {[
                      ["ID de legajo", displayValue(selectedRow.legajo.idLegajo)],
                      ["UDO presupuestaria", udoLabel(selectedRow.legajo)],
                      [
                        "UDO anterior (procedencia)",
                        selectedRow.legajo.udoAnterior
                          ? [
                              selectedRow.legajo.udoAnterior.codigo,
                              selectedRow.legajo.udoAnterior.descripcion,
                            ]
                              .filter(Boolean)
                              .join(" - ")
                          : "-",
                      ],
                      ["Secretaría", displayValue(selectedRow.legajo.secretaria?.nombre)],
                      ["Dirección", displayValue(selectedRow.legajo.direccion?.nombre)],
                      ["Unidad organizativa", displayValue(selectedRow.legajo.unidad?.nombre)],
                      ["Sector", displayValue(selectedRow.legajo.sector?.nombre)],
                      [
                        "Relación laboral",
                        displayValue(selectedRow.legajo.relacionLaboral?.descripcion),
                      ],
                      [
                        "Escalafón",
                        displayValue(selectedRow.legajo.categoria?.escalafon?.descripcion),
                      ],
                      ["Categoría", displayValue(selectedRow.legajo.categoria?.descripcion)],
                      ["Agrupamiento", displayValue(selectedRow.legajo.agrupamiento?.descripcion)],
                      ["Función", displayValue(selectedRow.legajo.funcion?.descripcion)],
                      [
                        "Dependencia",
                        displayValue(selectedRow.legajo.dependenciaRef?.idDependencia),
                      ],
                      ["Título asignado", displayValue(selectedRow.legajo.titulo?.descripcion)],
                      ["Afectado", selectedRow.legajo.afectado ? "Sí" : "No"],
                      ["Controlado", selectedRow.legajo.controlado ? "Sí" : "No"],
                      ["Controlado el", formatDateTime(selectedRow.legajo.controladoAt)],
                    ].map(([label, value]) => (
                      <div key={label} className="rounded-lg border border-border/60 p-3">
                        <p className="text-xs text-muted-foreground">{label}</p>
                        <p className="mt-1 break-words text-sm font-medium">{value}</p>
                      </div>
                    ))}
                  </div>
                </section>

                <section className="space-y-3 border-t border-border/60 pt-4">
                  <h2 className="text-sm font-semibold">Novedades</h2>
                  {loadingNovedades ? (
                    <p className="text-sm text-muted-foreground">Cargando novedades...</p>
                  ) : novedadesError ? (
                    <p role="alert" className="text-sm text-destructive">
                      No se pudieron cargar las novedades: {novedadesError}
                    </p>
                  ) : novedades.length === 0 ? (
                    <p className="text-sm text-muted-foreground">No hay novedades cargadas.</p>
                  ) : (
                    <div className="space-y-2">
                      {novedades.map((novedad) => (
                        <div
                          key={novedad.idNovedad}
                          className="rounded-lg border border-border/60 p-3"
                        >
                          <p className="font-medium">{novedad.tipoNovedad}</p>
                          <p className="mt-1 text-sm text-muted-foreground">
                            {formatIsoDate(novedad.fechaDesde)} al{" "}
                            {formatIsoDate(novedad.fechaHasta)}
                            {novedad.dias === null ? "" : ` · ${novedad.dias} días`}
                          </p>
                          <p className="mt-1 whitespace-pre-wrap text-sm">
                            {novedad.observaciones || "Sin observaciones"}
                          </p>
                        </div>
                      ))}
                    </div>
                  )}
                </section>
              </>
            )}
          </DialogContent>
        </Dialog>
      </div>
    </div>
  );
}
