# Standalone sort check

Compile QuadSortSmoke.java together with incari/port/QuadSort.java and
incari/port/ClientPerformance.java, using the game's fastutil dependency on the
classpath. Run QuadSortSmoke with the same classpath. It compares 600 randomized
inputs, including equal keys, signed zeros, infinities and NaNs, with a stable
reference sort and exercises the merge-sort fallback.
