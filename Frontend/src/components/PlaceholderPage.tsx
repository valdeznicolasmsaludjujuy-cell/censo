import { ClipboardText } from "@phosphor-icons/react";

interface PlaceholderPageProps {
  title: string;
  description: string;
}

export function PlaceholderPage({ title, description }: PlaceholderPageProps) {
  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-4xl">
        <div className="glass-panel rounded-[2rem] border border-border/60 p-6 shadow-lift sm:p-8">
          <div className="grid h-14 w-14 place-items-center rounded-2xl bg-primary/10 text-primary">
            <ClipboardText className="h-7 w-7" weight="duotone" />
          </div>

          <p className="mt-5 text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
            Ministerio de Salud
          </p>
          <h1 className="mt-2 text-2xl font-extrabold tracking-tight sm:text-3xl">{title}</h1>
          <p className="mt-2 max-w-2xl text-sm leading-relaxed text-muted-foreground">
            {description}
          </p>

          <div className="mt-6 rounded-2xl border border-dashed border-border bg-muted/40 p-5 text-sm text-muted-foreground">
            Pantalla pendiente de conectar con el backend. La estructura visual y la navegación ya
            están listas; falta reemplazar los datos de ejemplo por las llamadas a la API.
          </div>
        </div>
      </div>
    </div>
  );
}
