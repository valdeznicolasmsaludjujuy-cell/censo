import { createFileRoute } from "@tanstack/react-router";
import { PlanillaPage } from "@/components/PersonaFormPage";

export const Route = createFileRoute("/_authenticated/planilla")({
  head: () => ({ meta: [{ title: "Planilla a completar — Gestión de Personal" }] }),
  component: PlanillaPage,
});
