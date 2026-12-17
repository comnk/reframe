import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Emits a self-contained server for the Docker image
  output: "standalone",
  cacheComponents: true,
  partialPrefetching: true,
};

export default nextConfig;
