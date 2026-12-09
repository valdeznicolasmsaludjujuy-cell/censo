import { createFileRoute } from "@tanstack/react-router";
import { TrasladosUdoPage } from "@/components/TrasladosUdoPage";

export const Route = createFileRoute("/_authenticated/traslados")({
  head: () => ({ meta: [{ title: "Verificación de traslados — Gestión de Personal" }] }),
  component: TrasladosUdoPage,
});
