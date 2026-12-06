export const MOTIVOS_DE_REPORTE = ["ofensivo", "falso", "spam", "otro"] as const;

export type MotivoDeReporte = (typeof MOTIVOS_DE_REPORTE)[number];

export function motivoPrincipal(motivos: unknown): MotivoDeReporte | null {
  const conteo = typeof motivos === "object" && motivos !== null ? (motivos as Record<string, unknown>) : {};
  let principal: MotivoDeReporte | null = null;
  let maximo = 0;
  for (const motivo of MOTIVOS_DE_REPORTE) {
    const cantidad = Number(conteo[motivo] ?? 0);
    if (cantidad > maximo) {
      principal = motivo;
      maximo = cantidad;
    }
  }
  return principal;
}
