import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import NotFound from "./NotFound";

test("shows the not-found message", () => {
  render(
    <MemoryRouter>
      <NotFound />
    </MemoryRouter>
  );

  expect(screen.getByText("Page not found")).toBeTruthy();
});

test("has a link back to all polls", () => {
  render(
    <MemoryRouter>
      <NotFound />
    </MemoryRouter>
  );

  const link = screen.getByRole("link", { name: "Back to all polls" });

  expect(link.getAttribute("href")).toBe("/");
});