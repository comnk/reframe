// BACKEND_URL is set in docker-compose; the default is for running `next dev` on the host.
export const backend = process.env.BACKEND_URL ?? "http://localhost:8080";
