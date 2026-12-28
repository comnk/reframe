"use server";

import { redirect } from "next/navigation";
import { backend } from "./backend";

// Runs on the Next server, so the browser never talks to the backend directly.
// On success it redirects to the new simulation; it only returns when saving failed.
export async function createSimulation(simulation: {
  title: string;
  description: string;
  type: string;
}): Promise<false> {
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
