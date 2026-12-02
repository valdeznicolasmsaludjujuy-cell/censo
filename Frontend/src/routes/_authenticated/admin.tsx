import { createFileRoute, redirect } from "@tanstack/react-router";
import { useCallback, useEffect, useState } from "react";
import { toast } from "sonner";
import { CatalogWorkspace } from "@/components/admin/CatalogManager";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  ESTRUCTURA_CONFIGS,
  EMPTY_REFERENCES,
  OTROS_CATALOGOS_CONFIGS,
  loadCatalogReferences,
  type References,
} from "@/lib/catalogs";
import { getSession, isAdmin } from "@/lib/auth";

export const Route = createFileRoute("/_authenticated/admin")({
  beforeLoad: () => {
    const session = getSession();
    if (!session) throw redirect({ to: "/auth" });
    if (!isAdmin(session)) throw redirect({ to: "/planilla" });
  },
  head: () => ({ meta: [{ title: "Estructura organizativa — Gestión de Personal" }] }),
  component: AdminPage,
});

function errorMessage(e: unknown) {
  return e instanceof Error ? e.message : "Error inesperado";
}

function AdminPage() {
  const [estructuraKey, setEstructuraKey] = useState(ESTRUCTURA_CONFIGS[0]?.key ?? "udos");
  const [catalogosKey, setCatalogosKey] = useState(
    OTROS_CATALOGOS_CONFIGS[0]?.key ?? "agrupamientos",
  );
  const [references, setReferences] = useState<References>(EMPTY_REFERENCES);

  const refreshReferences = useCallback(async () => {
    try {
      setReferences(await loadCatalogReferences());
    } catch (e) {
      toast.error(errorMessage(e));
    }
  }, []);

  useEffect(() => {
    refreshReferences();
  }, [refreshReferences]);

  return (
    <div className="dark min-h-screen bg-[#080d19] text-slate-100">
      <div className="px-4 py-8 sm:px-6 lg:px-10">
        <div className="mx-auto max-w-7xl">
          <header className="mb-6">
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-indigo-300">
              Datos maestros
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight text-white">
              Estructura organizativa
            </h1>
            <p className="mt-1 text-sm text-slate-400">
              Administración de catálogos institucionales y jerarquía organizativa. Funciones y
              Títulos están disponibles en Otros catálogos.
            </p>
          </header>

          <Tabs defaultValue="estructura">
            <TabsList className="h-12 w-full justify-start rounded-2xl border-white/10 bg-[#0b1220]/80 p-1.5 sm:w-auto">
              <TabsTrigger
                value="estructura"
                className="rounded-xl px-5 data-[state=active]:border data-[state=active]:border-indigo-400/25 data-[state=active]:bg-indigo-500/20 data-[state=active]:text-indigo-100 data-[state=active]:shadow-none"
              >
                Estructura organizativa
              </TabsTrigger>
              <TabsTrigger
                value="catalogos"
                className="rounded-xl px-5 data-[state=active]:border data-[state=active]:border-indigo-400/25 data-[state=active]:bg-indigo-500/20 data-[state=active]:text-indigo-100 data-[state=active]:shadow-none"
              >
                Otros catálogos
              </TabsTrigger>
            </TabsList>

            <TabsContent value="estructura" className="mt-5">
              <CatalogWorkspace
                configs={ESTRUCTURA_CONFIGS}
                selectedKey={estructuraKey}
                onSelect={setEstructuraKey}
                references={references}
                onChanged={refreshReferences}
              />
            </TabsContent>
            <TabsContent value="catalogos" className="mt-5">
              <CatalogWorkspace
                configs={OTROS_CATALOGOS_CONFIGS}
                selectedKey={catalogosKey}
                onSelect={setCatalogosKey}
                references={references}
                onChanged={refreshReferences}
              />
            </TabsContent>
          </Tabs>
        </div>
      </div>
    </div>
  );
}
