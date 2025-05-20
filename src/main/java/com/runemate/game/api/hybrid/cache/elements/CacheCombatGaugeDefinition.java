package com.runemate.game.api.hybrid.cache.elements;

import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.cache.io.*;
import com.runemate.game.cache.item.*;
import java.io.*;
import lombok.*;

public class CacheCombatGaugeDefinition extends IncrementallyDecodedItem implements CombatGaugeDefinition {

    @Getter
    private final int id;
    @Getter
    private int frontSpriteId = -1;
    @Getter
    private int backSpriteId = -1;
    @Getter
    private int scale = 30;
    @Getter
    private int padding = 0;

    private int int1;
    private int int2 = 255;
    private int int3 = 255;
    private int int4 = -1;
    private int int5 = 1;
    private int int6 = 70;

    public CacheCombatGaugeDefinition(int id) {
        this.id = id;
    }

    @Override
    protected void decode(final Js5InputStream stream, final int opcode) throws IOException {
        if (opcode == 1)
        {
            stream.readUnsignedShort();
        }
        else if (opcode == 2)
        {
            int2 = stream.readUnsignedByte();
        }
        else if (opcode == 3)
        {
            int3 = stream.readUnsignedByte();
        }
        else if (opcode == 4)
        {
            int4 = 0;
        }
        else if (opcode == 5)
        {
            int6 = stream.readUnsignedShort();
        }
        else if (opcode == 6)
        {
            stream.readUnsignedByte();
        }
        else if (opcode == 7)
        {
            frontSpriteId = stream.readDefaultableUnsignedSmart();
        }
        else if (opcode == 8)
        {
            backSpriteId = stream.readDefaultableUnsignedSmart();
        }
        else if (opcode == 11)
        {
            int4 = stream.readUnsignedShort();
        }
        else if (opcode == 14)
        {
            scale = stream.readUnsignedByte();
        }
        else if (opcode == 15)
        {
            padding = stream.readUnsignedByte();
        }
    }
}
