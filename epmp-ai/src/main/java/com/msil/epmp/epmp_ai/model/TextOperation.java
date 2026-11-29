package com.msil.epmp.epmp_ai.model;

/**
 * Text operations the service supports. Each constant name must match a prompt key under
 * {@code epmp.ai.prompts} in {@code config.yml}.
 */
public enum TextOperation {
    /** Correct spelling and grammar only. */
    SPELL_CHECK,
    /** Improve grammar, clarity and readability. */
    IMPROVE,
    /** Rewrite more concisely without losing information. */
    SHORTEN,
    /** Rewrite in concise professional executive language. */
    EXECUTIVE,
    /** Summarise a project from verified project data. */
    SUMMARY
}
