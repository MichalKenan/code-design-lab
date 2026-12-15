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
