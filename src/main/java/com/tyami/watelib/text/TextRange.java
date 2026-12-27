package com.tyami.watelib.text;

/** Inclusive/exclusive character range used by range-specific styling. */
public record TextRange(int start, int end) {
    public TextRange {
        if (start < 0 || end < start) throw new IllegalArgumentException("Invalid text range");
    }
    public boolean contains(int index) { return index >= start && index < end; }
}
