# AI Use

## Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role

Implementer: wrote the `MyStringBuilder` class in `ex02/ai/src/test/MyStringBuilder.java` from the specification, and tested it.

## Main prompt(s)

"Implement exercise 2 based on the specification in a fresh context." The prompt limited reading to `ex02/spec.md` and the starting `MyStringBuilder.java`. It said not to read the assumptions files, `ex02/final/`, or earlier discussions and solutions. It allowed editing only `MyStringBuilder.java` and `ai-use.md`.

## Inputs provided

- `ex02/spec.md`
- `ex02/ai/src/test/MyStringBuilder.java` (starting file)
- `ex02/ai/src/test/MainTrain.java`, read only after implementing, to compile and test.

## Context

Fresh context, with no prior discussion or earlier solutions used.

## Notes

Edge cases from the spec were tested with temporary files kept outside the repository.

---

# AI Use: Requirements Analysis (assumptions-ai.md)

## Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role

Requirements Analyst: identified missing, ambiguous or unclear requirements in the exercise 2 description and wrote them to `ex02/assumptions-ai.md`. It did not implement the exercise or write the specification.

## Main prompt(s)

"Based only on that description, identify requirements that are missing, ambiguous, or need clarification." The prompt asked for the findings to be written in `ex02/assumptions-ai.md`, with each question explained briefly, without implementing the exercise or writing the final specification. It told Claude not to read `assumptions-human.md`, `spec.md`, existing solutions or other materials about the exercise, so that the findings would be independent of the student's own assumptions. It also asked to commit and push only that file with the message `Add AI assumptions for exercise 2`.

## Inputs provided

The analysis ran in an existing conversation, so these materials had already been attached to its context before the analysis prompt:

- The homework description PDF (`תרגילי בית.pdf`), which contains the original exercise 2 text (Builder / `MyStringBuilder`) along with the other exercises
- The course instructions PDF (`מעבדה לפתרון בעיות בעיצוב קוד.pdf`)
- The supplied `MyStringBuilder.java` and `MainTrain.java`

The context therefore did not contain only the exercise description. The prompt asked for an analysis based only on the original exercise description, and told Claude not to read `assumptions-human.md`, `spec.md`, existing solutions or other materials about the exercise. Claude did not open those files during the analysis.

## Context

Fresh context: no. The analysis was performed in an existing conversation that had already been used to set up the `ex02/` folder structure and to do repository cleanup (`.gitkeep` files, `.gitignore`, the workspace file), and in which the course documents and exercise files had been attached earlier. The independence of the analysis relied on the prompt's instructions, not on a clean context. No exercise 2 specification, human assumptions or solution had been read in this conversation.

## Notes

The result was committed as `ca75878` ("Add AI assumptions for exercise 2").
