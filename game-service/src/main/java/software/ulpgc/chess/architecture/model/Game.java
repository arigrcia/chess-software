package software.ulpgc.chess.architecture.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public record Game(List<Position> positions) implements Iterable<Position> {

    public Game {
        if (positions == null || positions.isEmpty()) {
            throw new IllegalArgumentException("A game needs at least its starting position");
        }
        positions = List.copyOf(positions);
    }

    public static Game start() {
        return new Game(List.of(Position.startingPosition()));
    }

    public Position current() {
        return positions.getLast();
    }

    public Game play(Move move) {
        List<Position> positions = new ArrayList<>(this.positions);
        positions.add(current().play(move));
        return new Game(positions);
    }

    @Override
    public Iterator<Position> iterator() {
        return new PositionIterator();
    }

    private class PositionIterator implements Iterator<Position> {
        private int index = 0;

        @Override
        public boolean hasNext() {
            return index < positions.size();
        }

        @Override
        public Position next() {
            if (!hasNext()) throw new NoSuchElementException("No more positions in this game");
            return positions.get(index++);
        }
    }
}