"use server";

import { backend } from "./backend";

// Runs on the Next server, so the browser never talks to the backend directly.
export async function createSimulation(simulation: {
  title: string;
  description: string;
  type: string;
}): Promise<boolean> {
  try {
    const res = await fetch(`${backend}/api/simulations`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(simulation),
      cache: "no-store",
    });
    return res.ok;
  } catch {
    return false;
  }
}
