import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import PollCard from "./PollCard";
import type { Poll } from "../api/polls";

function makePoll(overrides: Partial<Poll> = {}): Poll {
  return {
    id: 7,
    question: "Best language?",
    closesAt: null,
    closed: false,
    creatorId: 1,
    ...overrides,
  };
}

function renderCard(poll: Poll) {
  render(
    <MemoryRouter>
      <PollCard poll={poll} />
    </MemoryRouter>
  );
}

test("shows the question and Open for an open poll", () => {
  renderCard(makePoll());

  expect(screen.getByText("Best language?")).toBeTruthy();
  expect(screen.getByText(/Open/)).toBeTruthy();
});

test("shows Closed for a closed poll", () => {
  renderCard(makePoll({ closed: true }));

  expect(screen.getByText(/Closed/)).toBeTruthy();
});

test("shows the closing date only when closesAt is set", () => {
  renderCard(makePoll({ closesAt: "2030-01-15T10:00:00Z" }));

  expect(screen.getByText(/closes/)).toBeTruthy();
});

test("hides the closing date when closesAt is null", () => {
  renderCard(makePoll({ closesAt: null }));

  expect(screen.queryByText(/closes/)).toBeNull();
});

test("links to the poll detail page", () => {
  renderCard(makePoll({ id: 7 }));

  const link = screen.getByRole("link");

  expect(link.getAttribute("href")).toBe("/polls/7");
});