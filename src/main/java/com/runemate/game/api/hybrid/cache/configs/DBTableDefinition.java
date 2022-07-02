package com.runemate.game.api.hybrid.cache.configs;

import static com.runemate.game.api.hybrid.cache.db.DBTableIndex.*;

import com.runemate.game.api.hybrid.cache.*;
import com.runemate.game.cache.io.*;
import com.runemate.game.cache.item.*;
import java.io.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@CustomLog
public class DBTableDefinition extends IncrementallyDecodedItem {

    private final int id;
    private ScriptVarType[][] types;
    private Object[] defaultColumnValues;

    @Override
    protected void decode(final Js5InputStream stream, final int opcode) throws IOException {
        if (opcode == 1) {
            int numColumns = stream.readUnsignedByte();
            ScriptVarType[][] types = new ScriptVarType[numColumns][];
            Object[][] defaultValues = null;

            for (int setting = stream.readUnsignedByte(); setting != 255; setting = stream.readUnsignedByte()) {
                int columnId = setting & 0x7F;
                boolean hasDefault = (setting & 0x80) != 0;
                ScriptVarType[] columnTypes = new ScriptVarType[stream.readUnsignedByte()];
                for (int i = 0; i < columnTypes.length; i++) {
                    columnTypes[i] = ScriptVarType.forId(stream.readShortSmart());
                }
                types[columnId] = columnTypes;

                if (hasDefault) {
                    if (defaultValues == null) {
                        defaultValues = new Object[types.length][];
                    }

                    defaultValues[columnId] = decodeColumnFields(stream, columnTypes);
                }
            }

            setTypes(types);
            setDefaultColumnValues(defaultValues);
        } else {
            log.warn("Unrecognized dbtable opcode {}" + opcode);
        }
    }
}
