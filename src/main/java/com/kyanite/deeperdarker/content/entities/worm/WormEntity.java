package com.kyanite.deeperdarker.content.entities.worm;

public interface WormEntity {
    WormLike getWorm();
    void setWorm(WormLike worm);
    void tickWormEntity(int index);
    void updateIndex(int index);
}
