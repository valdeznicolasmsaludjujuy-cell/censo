import { useCallback, useEffect, useMemo, useState } from "react";
import { ArrowClockwise, ClipboardText, UsersThree, UserMinus } from "@phosphor-icons/react";
import { Bar, BarChart, Cell, CartesianGrid, Pie, PieChart, Tooltip, XAxis, YAxis } from "recharts";
import { toast } from "sonner";
import { ChartContainer, type ChartConfig } from "@/components/ui/chart";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { personasApi, type Legajo, type Persona } from "@/lib/api";
import { compareSpanish } from "@/lib/catalogs";

type Distribution = { label: string; count: number; color: string };

const chartConfig = {
  count: { label: "Personas", color: "var(--color-chart-1)" },
} satisfies ChartConfig;

const chartColors = [
  "var(--color-chart-1)",
  "var(--color-chart-2)",
  "var(--color-chart-3)",
  "var(--color-chart-4)",
  "var(--color-chart-5)",
];

function distribution(labels: string[], limit = 8): Distribution[] {
  const counts = new Map<string, number>();
  for (const label of labels) counts.set(label, (counts.get(label) ?? 0) + 1);

  const sorted = [...counts.entries()].sort(
    ([labelA, countA], [labelB, countB]) => countB - countA || compareSpanish(labelA, labelB),
  );
  const visible = sorted.slice(0, limit);
  if (sorted.length > limit) {
    visible.push(["Otros", sorted.slice(limit).reduce((total, [, count]) => total + count, 0)]);
  }
  return visible.map(([label, count], index) => ({
    label,
    count,
    color: chartColors[index % chartColors.length] ?? "var(--color-chart-1)",
  }));
}

function sexLabel(value?: string | null): string {
  switch (value?.trim().toLocaleUpperCase("es-AR")) {
    case "M":
    case "MASCULINO":
      return "Masculino";
    case "F":
    case "FEMENINO":
      return "Femenino";
    default:
      return "Sin especificar";
  }
}

function udoLabel(legajo: Legajo): string {
  const udo = legajo.udo;
  if (!udo) return "Sin asignar";
  const label = [udo.codigo, udo.descripcion].filter(Boolean).join(" - ");
  return label || `UDO ${udo.idUdo}`;
}

function relationLabel(relation?: { descripcion: string } | null): string {
  return relation?.descripcion?.trim() || "Sin asignar";
}

function latestLegajos(legajos: Legajo[]): Legajo[] {
  const byPerson = new Map<number, Legajo>();
  for (const legajo of legajos) {
    const personId = legajo.persona.idPersona;
    const current = byPerson.get(personId);
    if (!current || legajo.idLegajo > current.idLegajo) byPerson.set(personId, legajo);
  }
  return [...byPerson.values()];
}

function MetricCard({
  title,
  value,
  description,
  icon: Icon,
  loading,
}: {
  title: string;
  value: number;
  description: string;
  icon: typeof UsersThree;
  loading: boolean;
}) {
  return (
    <Card>
      <CardHeader className="flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">{title}</CardTitle>
        <Icon className="size-5 text-primary" aria-hidden="true" />
      </CardHeader>
      <CardContent>
        <p className="text-3xl font-bold tabular-nums">
          {loading ? "—" : value.toLocaleString("es-AR")}
        </p>
        <p className="mt-1 text-xs text-muted-foreground">{description}</p>
      </CardContent>
    </Card>
  );
}

function DistributionCard({
  title,
  description,
  data,
  pie = false,
  loading,
}: {
  title: string;
  description: string;
  data: Distribution[];
  pie?: boolean;
  loading: boolean;
}) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>{title}</CardTitle>
        <CardDescription>{description}</CardDescription>
      </CardHeader>
      <CardContent>
        {loading ? (
          <div className="grid h-64 place-items-center text-sm text-muted-foreground">
            Cargando datos...
          </div>
        ) : data.length === 0 ? (
          <div className="grid h-64 place-items-center text-sm text-muted-foreground">
            No hay datos para mostrar.
          </div>
        ) : (
          <>
            <ChartContainer config={chartConfig} className="h-64 w-full aspect-auto">
              {pie ? (
                <PieChart>
                  <Tooltip
                    content={({ active, payload }) =>
                      active && payload?.length ? (
                        <div className="rounded-lg border border-border bg-background px-3 py-2 text-sm shadow-lg">
                          <p className="font-medium">{payload[0]?.name}</p>
                          <p className="text-muted-foreground">
                            {Number(payload[0]?.value ?? 0).toLocaleString("es-AR")} personas
                          </p>
                        </div>
                      ) : null
                    }
                  />
                  <Pie
                    data={data}
                    dataKey="count"
                    nameKey="label"
                    innerRadius={58}
                    outerRadius={90}
                    paddingAngle={3}
                  >
                    {data.map((entry) => (
                      <Cell key={entry.label} fill={entry.color} />
                    ))}
                  </Pie>
                </PieChart>
              ) : (
                <BarChart data={data} layout="vertical" margin={{ left: 8, right: 16 }}>
                  <CartesianGrid horizontal={false} strokeDasharray="3 3" />
                  <XAxis type="number" allowDecimals={false} axisLine={false} tickLine={false} />
                  <YAxis
                    type="category"
                    dataKey="label"
                    width={135}
                    axisLine={false}
                    tickLine={false}
                    tick={{ fontSize: 11 }}
                  />
                  <Tooltip
                    formatter={(value) => [Number(value).toLocaleString("es-AR"), "Personas"]}
                    cursor={{ fill: "var(--muted)" }}
                  />
                  <Bar dataKey="count" fill="var(--color-count)" radius={[0, 5, 5, 0]} />
                </BarChart>
              )}
            </ChartContainer>
            <div className="mt-3 flex flex-wrap justify-center gap-x-4 gap-y-2">
              {data.map((entry) => (
                <div
                  key={entry.label}
                  className="flex items-center gap-2 text-xs text-muted-foreground"
                >
                  <span
                    className="size-2.5 rounded-sm"
                    style={{ backgroundColor: entry.color }}
                    aria-hidden="true"
                  />
                  <span>{entry.label}</span>
                  <span className="font-semibold tabular-nums text-foreground">{entry.count}</span>
                </div>
              ))}
            </div>
          </>
        )}
      </CardContent>
    </Card>
  );
}

export function DashboardPage() {
  const [personas, setPersonas] = useState<Persona[]>([]);
  const [legajos, setLegajos] = useState<Legajo[]>([]);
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
        loadError instanceof Error
          ? loadError.message
          : "No se pudieron cargar las estadísticas del dashboard";
      setError(message);
      toast.error(message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const currentLegajos = useMemo(() => latestLegajos(legajos), [legajos]);
  const peopleWithLegajo = useMemo(
    () => new Set(currentLegajos.map((legajo) => legajo.persona.idPersona)).size,
    [currentLegajos],
  );
  const peopleWithoutLegajo = Math.max(0, personas.length - peopleWithLegajo);

  const sexData = useMemo(
    () => distribution(personas.map((persona) => sexLabel(persona.sexo))),
    [personas],
  );
  const relationData = useMemo(
    () => distribution(currentLegajos.map((legajo) => relationLabel(legajo.relacionLaboral))),
    [currentLegajos],
  );
  const udoData = useMemo(() => distribution(currentLegajos.map(udoLabel)), [currentLegajos]);
  const functionData = useMemo(
    () => distribution(currentLegajos.map((legajo) => relationLabel(legajo.funcion))),
    [currentLegajos],
  );

  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-7xl space-y-6">
        <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
              Ministerio de Salud
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight">Dashboard</h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Indicadores del personal cargado y su estructura organizativa.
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

        <section
          aria-label="Resumen del personal"
          className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3"
        >
          <MetricCard
            title="Personas registradas"
            value={personas.length}
            description="Total de personas en el sistema"
            icon={UsersThree}
            loading={loading}
          />
          <MetricCard
            title="Legajos"
            value={peopleWithLegajo}
            description="Personas con legajo vigente"
            icon={ClipboardText}
            loading={loading}
          />
          <MetricCard
            title="Sin legajo"
            value={peopleWithoutLegajo}
            description="Personas que aún no tienen legajo"
            icon={UserMinus}
            loading={loading}
          />
        </section>

        <section aria-label="Gráficos de personal" className="grid gap-4 lg:grid-cols-2">
          <DistributionCard
            title="Personal por sexo"
            description="Distribución según los datos personales cargados"
            data={sexData}
            pie
            loading={loading}
          />
          <DistributionCard
            title="Personal por relación laboral"
            description="Relación laboral del legajo vigente por persona"
            data={relationData}
            loading={loading}
          />
          <DistributionCard
            title="Personal por UDO presupuestaria"
            description="Distribución organizativa según el legajo vigente"
            data={udoData}
            loading={loading}
          />
          <DistributionCard
            title="Personal por función"
            description="Funciones registradas en los legajos vigentes"
            data={functionData}
            loading={loading}
          />
        </section>
      </div>
    </div>
  );
}
