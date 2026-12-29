"use server";

import { headers } from "next/headers";
import { redirect } from "next/navigation";
import { backend } from "./backend";

export type Configuration = {
  title: string;
  description: string;
  type: string;
  aiRole: string;
  userRole: string;
  objective: string;
  difficulty: string;
  aiBehavior: string;
  evaluationCriteria: string[];
};

export type Generated =
  | { config: Configuration }
  | { error: string; retryAfter?: number };

// Runs on the Next server, so the browser never talks to the backend directly.
// The backend limits requests per client, and it only sees this server, so pass on the browser's address.
export async function generateConfiguration(prompt: string): Promise<Generated> {
  const incoming = await headers();
  const client = incoming.get("x-forwarded-for") ?? incoming.get("x-real-ip");
  try {
    const res = await fetch(`${backend}/api/simulations/generate`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...(client ? { "X-Forwarded-For": client } : {}),
      },
      body: JSON.stringify({ prompt }),
      cache: "no-store",
      signal: AbortSignal.timeout(30_000),
    });
    if (res.ok) return { config: await res.json() };
    const body = await res.json().catch(() => null);
    const message = Object.values<string>(body?.errors ?? {})[0];
    const retryAfter = Number(res.headers.get("Retry-After")) || undefined;
    return {
      error: message ?? "The simulation could not be generated. Try again.",
      retryAfter,
    };
  } catch {
    return { error: "The simulation could not be generated. Try again." };
  }
}

// On success it redirects to the new simulation; it only returns when saving failed.
export async function createSimulation(simulation: Configuration): Promise<false> {
  let id: string;
  try {
    const res = await fetch(`${backend}/api/simulations`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(simulation),
      cache: "no-store",
    });
    if (!res.ok) return false;
    id = (await res.json()).id;
  } catch {
    return false;
  }
  redirect(`/simulations/${id}`);
}
