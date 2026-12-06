export const MOTIVOS_DE_REPORTE = ["ofensivo", "falso", "spam", "otro"] as const;

export type MotivoDeReporte = (typeof MOTIVOS_DE_REPORTE)[number];
