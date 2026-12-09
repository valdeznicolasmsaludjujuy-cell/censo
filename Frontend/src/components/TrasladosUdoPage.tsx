import { useCallback, useEffect, useState } from "react";
import { ArrowClockwise, CheckCircle, XCircle } from "@phosphor-icons/react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { trasladosUdoApi, type TrasladoUdo } from "@/lib/api";

export function TrasladosUdoPage() {
  const [traslados, setTraslados] = useState<TrasladoUdo[]>([]);
  const [loading, setLoading] = useState(true);
  const [resolving, setResolving] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setTraslados(await trasladosUdoApi.listPending());
    } catch (loadError) {
      const message =
        loadError instanceof Error ? loadError.message : "No se pudieron cargar los traslados";
      setError(message);
      toast.error(message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  async function resolve(traslado: TrasladoUdo, aceptado: boolean) {
    setResolving(traslado.idTraslado);
    try {
      await trasladosUdoApi.decide(traslado.idTraslado, aceptado);
      toast.success(
        aceptado
          ? "Traslado aceptado. El legajo ya figura en esta UDO y puede editarse desde Planilla."
          : "Traslado rechazado. El legajo continúa en su UDO anterior.",
      );
      await load();
    } catch (decisionError) {
      toast.error(
        decisionError instanceof Error ? decisionError.message : "No se pudo resolver el traslado",
      );
    } finally {
      setResolving(null);
    }
  }

  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-7xl space-y-6">
        <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
              Planilla
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight">
              Verificación de traslados
            </h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Revisá los legajos afectados solicitados para esta UDO. El traslado se aplica al
              aceptarlo.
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
            className="rounded-xl border border-destructive/30 bg-destructive/5 p-4 text-sm"
          >
            No se pudieron consultar las solicitudes: {error}
          </div>
        )}

        <div className="text-sm text-muted-foreground">
          {loading
            ? "Cargando solicitudes..."
            : `${traslados.length.toLocaleString("es-AR")} traslados pendientes`}
        </div>

        <div className="glass-panel overflow-x-auto rounded-2xl border border-border/60">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Apellido y nombre</TableHead>
                <TableHead>DNI</TableHead>
                <TableHead>UDO anterior</TableHead>
                <TableHead>UDO actual / destino</TableHead>
                <TableHead>Solicitado</TableHead>
                <TableHead className="text-right">Verificación</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {loading ? (
                <TableRow>
                  <TableCell colSpan={6} className="py-8 text-center text-muted-foreground">
                    Cargando...
                  </TableCell>
                </TableRow>
              ) : traslados.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} className="py-8 text-center text-muted-foreground">
                    {error
                      ? "No se pudieron cargar las solicitudes."
                      : "No hay traslados pendientes."}
                  </TableCell>
                </TableRow>
              ) : (
                traslados.map((traslado) => (
                  <TableRow key={traslado.idTraslado}>
                    <TableCell className="font-medium">{traslado.apellidoNombre}</TableCell>
                    <TableCell>{traslado.dni || "-"}</TableCell>
                    <TableCell>{traslado.udoAnterior}</TableCell>
                    <TableCell>{traslado.udoActual}</TableCell>
                    <TableCell>
                      {new Date(traslado.solicitadoAt).toLocaleDateString("es-AR")}
                    </TableCell>
                    <TableCell>
                      <div className="flex justify-end gap-2">
                        <Button
                          type="button"
                          size="sm"
                          onClick={() => void resolve(traslado, true)}
                          disabled={resolving !== null}
                        >
                          <CheckCircle aria-hidden="true" />
                          Aceptar
                        </Button>
                        <Button
                          type="button"
                          size="sm"
                          variant="outline"
                          onClick={() => void resolve(traslado, false)}
                          disabled={resolving !== null}
                        >
                          <XCircle aria-hidden="true" />
                          Rechazar
                        </Button>
                      </div>
                    </TableCell>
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
