package com.farmgame.save;

import java.io.Serializable;

public record PlayerState(int worldX, int worldY, String direction) implements Serializable {
    private static final long serialVersionUID = 1L;
}
