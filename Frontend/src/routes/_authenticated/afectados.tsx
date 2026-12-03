import { createFileRoute } from "@tanstack/react-router";
import { AfectadosPage } from "@/components/AfectadosPage";

export const Route = createFileRoute("/_authenticated/afectados")({
  head: () => ({ meta: [{ title: "Afectados — Gestión de Personal" }] }),
  component: AfectadosPage,
});
