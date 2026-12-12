import { render, screen } from "@testing-library/react";
import LoginPage from "./LoginPage";

test("shows the app title", () => {
  render(<LoginPage />);

  expect(screen.getByRole("heading", { name: "Polls" })).toBeTruthy();
});

test("GitHub link points to the GitHub OAuth endpoint", () => {
  render(<LoginPage />);

  const link = screen.getByRole("link", { name: "Continue with GitHub" });

  expect(link.getAttribute("href")).toBe(
    "http://localhost:8080/oauth2/authorization/github"
  );
});

test("Google link points to the Google OAuth endpoint", () => {
  render(<LoginPage />);

  const link = screen.getByRole("link", { name: "Continue with Google" });

  expect(link.getAttribute("href")).toBe(
    "http://localhost:8080/oauth2/authorization/google"
  );
});