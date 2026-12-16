public class Pair<First  extends Comparable<First>,
                  Second extends Comparable<Second>> implements Comparable<Object> {
    public Pair(First first, Second second) {
        this.first = first;
        this.second = second;
    }

    public First getFirst() {
        return first;
    }

    public Second getSecond() {
        return second;
    }

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        @SuppressWarnings("unchecked")
        Pair<First, Second> pair = (Pair<First, Second>)o;

        if (first  != null ? !first.equals(pair.first)   : pair.first  != null) return false;
        if (second != null ? !second.equals(pair.second) : pair.second != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = first != null ? first.hashCode() : 0;
        result = 31 * result + (second != null ? second.hashCode() : 0);
        return result;
    }

    public int compareTo(Object o) {
        if (this == o) return 0;
        if (o == null || getClass() != o.getClass()) throw new IllegalArgumentException("Cannot compare");
        @SuppressWarnings("unchecked")
        Pair<First, Second> pair = (Pair<First, Second>)o;
        int result = this.first.compareTo(pair.first);
        if (result == 0) {
            result = this.second.compareTo(pair.second);
        }
        return result;
    }

    private final First first;
    private final Second second;
}
