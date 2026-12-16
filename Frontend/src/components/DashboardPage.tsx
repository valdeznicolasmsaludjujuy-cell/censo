import { useMemo, useState } from "react";
import {
  ArrowClockwise,
  Check,
  ClipboardText,
  UsersThree,
  UserMinus,
  CaretDown,
} from "@phosphor-icons/react";
import { Bar, BarChart, Cell, CartesianGrid, Pie, PieChart, Tooltip, XAxis, YAxis } from "recharts";
import { toast } from "sonner";
import { ChartContainer, type ChartConfig } from "@/components/ui/chart";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { ScrollArea } from "@/components/ui/scroll-area";
import type { Legajo, Persona } from "@/lib/api";
import { compareSpanish } from "@/lib/catalogs";
import { useRegistryData } from "@/lib/useRegistryData";

type Distribution = { label: string; count: number; color: string };

const chartConfig = {
  count: { label: "Personas", color: "var(--color-chart-1)" },
} satisfies ChartConfig;

const chartColors = [
  "#2563eb",
  "#ea580c",
  "#16a34a",
  "#db2777",
  "#7c3aed",
  "#0891b2",
  "#ca8a04",
  "#dc2626",
  "#4f46e5",
  "#0d9488",
  "#65a30d",
  "#9333ea",
];

type ChartType = "bar" | "column" | "pie" | "donut";

const chartTypes: { value: ChartType; label: string }[] = [
  { value: "bar", label: "Barras" },
  { value: "column", label: "Columnas" },
  { value: "pie", label: "Circular" },
  { value: "donut", label: "Dona" },
];

const ageRanges = [
  "Menos de 18",
  "18 a 29",
  "30 a 39",
  "40 a 49",
  "50 a 59",
  "60 o más",
  "Sin fecha de nacimiento",
];

function distribution(labels: string[], limit = 8, preferredOrder?: string[]): Distribution[] {
  const counts = new Map<string, number>();
  for (const label of labels) counts.set(label, (counts.get(label) ?? 0) + 1);

  const order = new Map((preferredOrder ?? []).map((label, index) => [label, index]));
  const sorted = [...counts.entries()].sort(([labelA, countA], [labelB, countB]) => {
    if (preferredOrder) {
      return (
        (order.get(labelA) ?? Number.MAX_SAFE_INTEGER) -
          (order.get(labelB) ?? Number.MAX_SAFE_INTEGER) || compareSpanish(labelA, labelB)
      );
    }
    return countB - countA || compareSpanish(labelA, labelB);
  });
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

function ageRange(fechaNacimiento?: string | null): string {
  if (!fechaNacimiento) return "Sin fecha de nacimiento";
  const [year, month, day] = fechaNacimiento.split("-").map(Number);
  if (!year || !month || !day) return "Sin fecha de nacimiento";

  const today = new Date();
  let age = today.getFullYear() - year;
  if (today.getMonth() + 1 < month || (today.getMonth() + 1 === month && today.getDate() < day)) {
    age -= 1;
  }
  if (age < 0 || age > 120) return "Sin fecha de nacimiento";
  if (age < 18) return "Menos de 18";
  if (age < 30) return "18 a 29";
  if (age < 40) return "30 a 39";
  if (age < 50) return "40 a 49";
  if (age < 60) return "50 a 59";
  return "60 o más";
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
  initialType = "bar",
  loading,
}: {
  title: string;
  description: string;
  data: Distribution[];
  initialType?: ChartType;
  loading: boolean;
}) {
  const [chartType, setChartType] = useState<ChartType>(initialType);
  const isCircular = chartType === "pie" || chartType === "donut";
  const chartHeight = isCircular ? 256 : Math.max(320, data.length * 34);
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
            <div className="mb-3 flex flex-wrap gap-1.5" aria-label={`Tipo de gráfico: ${title}`}>
              {chartTypes.map((option) => (
                <Button
                  key={option.value}
                  type="button"
                  size="sm"
                  variant={chartType === option.value ? "default" : "outline"}
                  onClick={() => setChartType(option.value)}
                  aria-pressed={chartType === option.value}
                >
                  {option.label}
                </Button>
              ))}
            </div>
            <ChartContainer
              config={chartConfig}
              className="w-full aspect-auto"
              style={{ height: chartHeight }}
            >
              {isCircular ? (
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
                    innerRadius={chartType === "donut" ? 58 : 0}
                    outerRadius={95}
                    paddingAngle={3}
                  >
                    {data.map((entry) => (
                      <Cell key={entry.label} fill={entry.color} />
                    ))}
                  </Pie>
                </PieChart>
              ) : (
                <BarChart
                  data={data}
                  layout={chartType === "bar" ? "vertical" : "horizontal"}
                  margin={{ left: 8, right: 16, bottom: chartType === "column" ? 72 : 0 }}
                >
                  <CartesianGrid
                    horizontal={chartType === "bar"}
                    vertical={chartType === "column"}
                    strokeDasharray="3 3"
                  />
                  <XAxis
                    type={chartType === "bar" ? "number" : "category"}
                    dataKey={chartType === "bar" ? undefined : "label"}
                    allowDecimals={false}
                    axisLine={false}
                    tickLine={false}
                    tick={{ fontSize: 10 }}
                    angle={chartType === "column" ? -40 : 0}
                    textAnchor={chartType === "column" ? "end" : "middle"}
                    interval={chartType === "column" ? 0 : "preserveEnd"}
                    height={chartType === "column" ? 88 : 30}
                  />
                  <YAxis
                    type={chartType === "bar" ? "category" : "number"}
                    dataKey={chartType === "bar" ? "label" : undefined}
                    width={chartType === "bar" ? 180 : 50}
                    axisLine={false}
                    tickLine={false}
                    tick={{ fontSize: 11 }}
                    allowDecimals={false}
                  />
                  <Tooltip
                    formatter={(value) => [Number(value).toLocaleString("es-AR"), "Personas"]}
                    cursor={{ fill: "var(--muted)" }}
                  />
                  <Bar
                    dataKey="count"
                    fill="var(--color-count)"
                    radius={chartType === "bar" ? [0, 5, 5, 0] : [5, 5, 0, 0]}
                  >
                    {data.map((entry) => (
                      <Cell key={entry.label} fill={entry.color} />
                    ))}
                  </Bar>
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
  const { personas, legajos, loading, refreshing, error, refresh } = useRegistryData();
  const [selectedUdoIds, setSelectedUdoIds] = useState<number[]>([]);

  async function load() {
    try {
      await refresh();
    } catch (loadError) {
      const message =
        loadError instanceof Error
          ? loadError.message
          : "No se pudieron cargar las estadísticas del dashboard";
      toast.error(message);
    }
  }

  const currentLegajos = useMemo(() => latestLegajos(legajos), [legajos]);
  const availableUdos = useMemo(() => {
    const udos = new Map<number, { id: number; label: string }>();
    for (const legajo of currentLegajos) {
      if (legajo.udo) {
        udos.set(legajo.udo.idUdo, { id: legajo.udo.idUdo, label: udoLabel(legajo) });
      }
    }
    return [...udos.values()].sort((a, b) => compareSpanish(a.label, b.label));
  }, [currentLegajos]);
  const isAllUdosSelected =
    selectedUdoIds.length === 0 || selectedUdoIds.length === availableUdos.length;
  const filteredLegajos = useMemo(
    () =>
      isAllUdosSelected
        ? currentLegajos
        : currentLegajos.filter(
            (legajo) => legajo.udo && selectedUdoIds.includes(legajo.udo.idUdo),
          ),
    [currentLegajos, isAllUdosSelected, selectedUdoIds],
  );
  const filteredPersonas = useMemo(() => {
    if (isAllUdosSelected) return personas;
    const personaIds = new Set(filteredLegajos.map((legajo) => legajo.persona.idPersona));
    return personas.filter((persona) => personaIds.has(persona.idPersona));
  }, [filteredLegajos, isAllUdosSelected, personas]);
  const peopleWithLegajo = useMemo(
    () => new Set(filteredLegajos.map((legajo) => legajo.persona.idPersona)).size,
    [filteredLegajos],
  );
  const totalPeopleWithLegajo = useMemo(
    () => new Set(currentLegajos.map((legajo) => legajo.persona.idPersona)).size,
    [currentLegajos],
  );
  const peopleWithoutLegajo = Math.max(0, personas.length - totalPeopleWithLegajo);

  const sexData = useMemo(
    () => distribution(filteredPersonas.map((persona) => sexLabel(persona.sexo))),
    [filteredPersonas],
  );
  const relationData = useMemo(
    () => distribution(filteredLegajos.map((legajo) => relationLabel(legajo.relacionLaboral))),
    [filteredLegajos],
  );
  const udoData = useMemo(() => distribution(filteredLegajos.map(udoLabel)), [filteredLegajos]);
  const functionData = useMemo(
    () =>
      distribution(
        filteredLegajos.map((legajo) => relationLabel(legajo.funcion)),
        Infinity,
      ),
    [filteredLegajos],
  );
  const ageData = useMemo(() => {
    const peopleById = new Map(personas.map((persona) => [persona.idPersona, persona]));
    return distribution(
      filteredLegajos.map((legajo) =>
        ageRange(peopleById.get(legajo.persona.idPersona)?.fechaNacimiento),
      ),
      Infinity,
      ageRanges,
    );
  }, [filteredLegajos, personas]);
  const groupingData = useMemo(
    () =>
      distribution(
        filteredLegajos.map((legajo) => relationLabel(legajo.agrupamiento)),
        Infinity,
      ),
    [filteredLegajos],
  );
  const escalafonData = useMemo(
    () =>
      distribution(
        filteredLegajos.map((legajo) => relationLabel(legajo.categoria?.escalafon)),
        Infinity,
      ),
    [filteredLegajos],
  );
  const toggleUdo = (id: number, checked: boolean) => {
    setSelectedUdoIds((current) => {
      const currentSelection =
        current.length === 0 || current.length === availableUdos.length
          ? availableUdos.map((udo) => udo.id)
          : current;
      const selected = checked
        ? [...currentSelection, id]
        : currentSelection.filter((value) => value !== id);
      const uniqueSelected = [...new Set(selected)];
      return uniqueSelected.length >= availableUdos.length ? [] : uniqueSelected;
    });
  };
  const selectedUdoLabel = isAllUdosSelected
    ? "Todas las UDO"
    : `${selectedUdoIds.length} UDO${selectedUdoIds.length === 1 ? "" : "s"} seleccionada${selectedUdoIds.length === 1 ? "" : "s"}`;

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
          <Button type="button" variant="outline" onClick={() => void load()} disabled={refreshing}>
            <ArrowClockwise className={`mr-2 size-4 ${refreshing ? "animate-spin" : ""}`} />
            Actualizar datos
          </Button>
        </header>

        <Card>
          <CardHeader>
            <CardTitle>Filtrar informe por UDO</CardTitle>
            <CardDescription>
              Elegí una o varias UDO. Los indicadores y gráficos se actualizarán con el personal
              asignado a la selección.
            </CardDescription>
          </CardHeader>
          <CardContent>
            <Popover>
              <PopoverTrigger asChild>
                <Button
                  type="button"
                  variant="outline"
                  className="w-full justify-between sm:max-w-md"
                  disabled={loading || availableUdos.length === 0}
                >
                  <span className="truncate">{selectedUdoLabel}</span>
                  <CaretDown className="ml-2 size-4 shrink-0" aria-hidden="true" />
                </Button>
              </PopoverTrigger>
              <PopoverContent align="start" className="w-[min(22rem,calc(100vw-2rem))] p-2">
                <Button
                  type="button"
                  variant="ghost"
                  className="mb-1 w-full justify-start"
                  onClick={() => setSelectedUdoIds([])}
                >
                  <Check className="mr-2 size-4" aria-hidden="true" />
                  Todas las UDO
                </Button>
                <ScrollArea className="h-64">
                  <div className="space-y-1 p-1">
                    {availableUdos.map((udo) => {
                      const checked = isAllUdosSelected || selectedUdoIds.includes(udo.id);
                      return (
                        <label
                          key={udo.id}
                          className="flex cursor-pointer items-center gap-2 rounded-md px-2 py-2 text-sm hover:bg-accent"
                        >
                          <Checkbox
                            checked={checked}
                            onCheckedChange={(value) => toggleUdo(udo.id, value === true)}
                          />
                          <span className="truncate">{udo.label}</span>
                        </label>
                      );
                    })}
                  </div>
                </ScrollArea>
              </PopoverContent>
            </Popover>
          </CardContent>
        </Card>

        {error && (
          <div
            role="alert"
            className="flex flex-col gap-3 rounded-xl border border-destructive/30 bg-destructive/5 p-4 text-sm sm:flex-row sm:items-center sm:justify-between"
          >
            <span>No se pudieron consultar las APIs de personas y legajos: {error}</span>
            <Button
              type="button"
              variant="outline"
              onClick={() => void load()}
              disabled={refreshing}
            >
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
            value={filteredPersonas.length}
            description={
              isAllUdosSelected
                ? "Total de personas en el sistema"
                : "Personas en las UDO seleccionadas"
            }
            icon={UsersThree}
            loading={loading}
          />
          <MetricCard
            title="Legajos"
            value={peopleWithLegajo}
            description="Personas con legajo vigente en la selección"
            icon={ClipboardText}
            loading={loading}
          />
          <MetricCard
            title="Sin legajo"
            value={peopleWithoutLegajo}
            description={
              isAllUdosSelected
                ? "Personas que aún no tienen legajo"
                : "Total global; no se atribuye a las UDO seleccionadas"
            }
            icon={UserMinus}
            loading={loading}
          />
        </section>

        <section aria-label="Gráficos de personal" className="grid gap-4 lg:grid-cols-2">
          <DistributionCard
            title="Personal por sexo"
            description="Distribución según los datos personales cargados"
            data={sexData}
            initialType="donut"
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
            initialType="pie"
            loading={loading}
          />
          <DistributionCard
            title="Personal por función"
            description="Funciones registradas en los legajos vigentes de la selección"
            data={functionData}
            initialType="column"
            loading={loading}
          />
          <DistributionCard
            title="Personal por rango etario"
            description="Edad de personas con legajo vigente, calculada desde su fecha de nacimiento"
            data={ageData}
            initialType="column"
            loading={loading}
          />
          <DistributionCard
            title="Personal por agrupamiento"
            description="Agrupamientos registrados en los legajos vigentes de la selección"
            data={groupingData}
            initialType="pie"
            loading={loading}
          />
          <DistributionCard
            title="Personal por escalafón"
            description="Escalafones asociados a la categoría de cada legajo vigente"
            data={escalafonData}
            initialType="donut"
            loading={loading}
          />
        </section>
      </div>
    </div>
  );
}
