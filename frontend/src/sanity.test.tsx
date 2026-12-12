import { render, screen } from "@testing-library/react";

test("renders a heading", () => {
  render(<h1>Hello polls</h1>);
  expect(screen.getByText("Hello polls")).toBeTruthy();
});