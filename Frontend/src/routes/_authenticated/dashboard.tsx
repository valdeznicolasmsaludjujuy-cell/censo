import { createFileRoute, redirect } from "@tanstack/react-router";
import { DashboardPage } from "@/components/DashboardPage";
import { getSession, isAdmin } from "@/lib/auth";

export const Route = createFileRoute("/_authenticated/dashboard")({
  beforeLoad: () => {
    const session = getSession();
    if (!session) throw redirect({ to: "/auth" });
    if (!isAdmin(session)) throw redirect({ to: "/planilla" });
  },
  head: () => ({
    meta: [
      { title: "Dashboard — Gestión de Personal" },
      { name: "description", content: "Estadísticas globales y por estructura organizativa." },
    ],
  }),
  component: DashboardPage,
});
