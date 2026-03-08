import { render, screen } from "@testing-library/react";
import { expect, test, vi } from "vitest";
import App from "./App";

vi.stubGlobal("fetch", vi.fn(() => Promise.resolve({
  ok: true,
  json: () => Promise.resolve([])
})));

test("renders title", async () => {
  render(<App />);
  expect(screen.getByText("ClaimInsight360")).toBeInTheDocument();
});
