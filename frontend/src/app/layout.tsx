import type { Metadata } from "next";
import { Libre_Franklin } from "next/font/google";
import "./globals.scss";

const franklin = Libre_Franklin({
  variable: "--font-franklin",
  subsets: ["latin"],
  weight: ["400", "500", "700"],
});

export const metadata: Metadata = {
  title: "Verbal",
  description:
    "Practice real conversations out loud with an AI that plays the other side.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en" className={franklin.variable}>
      <body>{children}</body>
    </html>
  );
}
