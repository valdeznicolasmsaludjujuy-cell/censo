import { useQuery } from "@tanstack/react-query";
import { getSession } from "@/lib/auth";
import { personasApi, type Legajo, type Persona } from "@/lib/api";

type RegistryData = { personas: Persona[]; legajos: Legajo[] };

export function useRegistryData() {
  const session = getSession();
  const query = useQuery({
    queryKey: [
      "personas-legajos",
      session?.username ?? "",
      session?.idUdo ?? null,
      session?.todasUdos ?? false,
      session?.roles.join(",") ?? "",
    ],
    queryFn: async (): Promise<RegistryData> => {
      const [personas, legajos] = await Promise.all([
        personasApi.list(),
        personasApi.listLegajos(),
      ]);
      return { personas, legajos };
    },
    staleTime: 60_000,
    gcTime: 5 * 60_000,
    retry: false,
  });

  return {
    personas: query.data?.personas ?? [],
    legajos: query.data?.legajos ?? [],
    loading: query.isPending,
    refreshing: query.isFetching,
    error:
      query.error instanceof Error
        ? query.error.message
        : query.error
          ? "No se pudieron cargar personas y legajos"
          : null,
    refresh: async () => {
      const result = await query.refetch();
      if (result.error) throw result.error;
    },
  };
}
