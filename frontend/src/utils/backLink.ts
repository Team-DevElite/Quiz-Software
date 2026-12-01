/**
 * Router state passed when opening a quiz, so the quiz and results pages can link
 * back to wherever the student came from (main list or a category list).
 */
export interface BackLinkState {
  backTo: string;
  backLabel: string;
}

const DEFAULT_BACK_LINK: BackLinkState = { backTo: '/', backLabel: 'All quizzes' };

/** Reads a back link from `location.state`, falling back to the main quiz list. */
export function readBackLink(state: unknown): BackLinkState {
  if (state && typeof state === 'object') {
    const { backTo, backLabel } = state as Partial<BackLinkState>;
    // Only accept in-app paths ("/..."), never protocol-relative URLs ("//...").
    if (
      typeof backTo === 'string' &&
      typeof backLabel === 'string' &&
      backTo.startsWith('/') &&
      !backTo.startsWith('//')
    ) {
      return { backTo, backLabel };
    }
  }
  return DEFAULT_BACK_LINK;
}
