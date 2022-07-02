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
package com.runemate.game.api.hybrid.cache.configs;

import static com.runemate.game.api.hybrid.cache.db.DBTableIndex.decodeColumnFields;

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
		if (opcode == 1)
		{
			int numColumns = stream.readUnsignedByte();
			ScriptVarType[][] types = new ScriptVarType[numColumns][];
			Object[][] defaultValues = null;

			for (int setting = stream.readUnsignedByte(); setting != 255; setting = stream.readUnsignedByte())
			{
				int columnId = setting & 0x7F;
				boolean hasDefault = (setting & 0x80) != 0;
				ScriptVarType[] columnTypes = new ScriptVarType[stream.readUnsignedByte()];
				for (int i = 0; i < columnTypes.length; i++)
				{
					columnTypes[i] = ScriptVarType.forId(stream.readShortSmart());
				}
				types[columnId] = columnTypes;

				if (hasDefault)
				{
					if (defaultValues == null)
					{
						defaultValues = new Object[types.length][];
					}

					defaultValues[columnId] = decodeColumnFields(stream, columnTypes);
				}
			}

			setTypes(types);
			setDefaultColumnValues(defaultValues);
		}
		else
		{
			log.warn("Unrecognized dbtable opcode {}" + opcode);
		}
	}
}
