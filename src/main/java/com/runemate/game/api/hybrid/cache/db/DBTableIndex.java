/*
 * Copyright (c) 2022, Joshua Filby <joshua@filby.me>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.runemate.game.api.hybrid.cache.db;

import com.runemate.game.api.hybrid.cache.*;
import com.runemate.game.cache.io.*;
import com.runemate.game.cache.item.*;
import java.io.*;
import java.util.*;
import lombok.*;

@Data
public class DBTableIndex implements DecodedItem {

    private final int tableId;
    private final int columnId;
    private BaseVarType[] tupleTypes;
    private List<Map<Object, List<Integer>>> tupleIndexes;

    public DBTableIndex(final int tableId, final int columnId) {
        this.tableId = tableId;
        this.columnId = columnId;
    }

    @Override
    public void decode(final Js5InputStream stream) throws IOException {
        int tupleSize = stream.readVarInt2();
        BaseVarType[] tupleTypes = new BaseVarType[tupleSize];
        List<Map<Object, List<Integer>>> tupleIndexes = new ArrayList<>(tupleSize);

        for (int i = 0; i < tupleSize; i++) {
            tupleTypes[i] = BaseVarType.forId(stream.readUnsignedByte());

            int valueCount = stream.readVarInt2();
            Map<Object, List<Integer>> valueToRows = new HashMap<>(valueCount);

            while (valueCount-- > 0) {
                Object value = decodeValue(tupleTypes[i], stream);

                int rowCount = stream.readVarInt2();
                List<Integer> rowIds = new ArrayList<>(rowCount);

                while (rowCount-- > 0) {
                    rowIds.add(stream.readVarInt2());
                }

                valueToRows.put(value, rowIds);
            }

            tupleIndexes.add(i, valueToRows);
        }

        setTupleTypes(tupleTypes);
        setTupleIndexes(tupleIndexes);
    }

    private static Object decodeValue(BaseVarType baseType, Js5InputStream stream) throws IOException {
        switch (baseType) {
            case INTEGER:
                return stream.readInt();
            case LONG:
                return stream.readLong();
            case STRING:
                return stream.readCStyleLatin1String();
        }
        return null;
    }

    public static Object[] decodeColumnFields(Js5InputStream stream, ScriptVarType[] types) throws IOException {
        int fieldCount = stream.readShortSmart();
        Object[] values = new Object[fieldCount * types.length];

        for (int fieldIndex = 0; fieldIndex < fieldCount; fieldIndex++)
        {
            for (int typeIndex = 0; typeIndex < types.length; typeIndex++)
            {
                ScriptVarType type = types[typeIndex];
                int valuesIndex = fieldIndex * types.length + typeIndex;

                if (type == ScriptVarType.STRING)
                {
                    values[valuesIndex] = stream.readCStyleLatin1String();
                }
                else
                {
                    values[valuesIndex] = stream.readInt();
                }
            }
        }

        return values;
    }
}
