package com.github.wohaopa.myCtmLib.client.resource;

import java.lang.reflect.Type;

import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSectionSerializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class MyCTMLibMetadataSectionSerializer implements IMetadataSectionSerializer {

    @Override
    public MyCTMLibMetadataSection deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context)
        throws JsonParseException {
        JsonObject json = jsonElement.getAsJsonObject();

        return new MyCTMLibMetadataSection(json);
    }

    @Override
    public String getSectionName() {
        return "myctmlib";
    }

    @SideOnly(Side.CLIENT)
    public static class MyCTMLibMetadataSection implements IMetadataSection {

        private final JsonObject json;

        public MyCTMLibMetadataSection(JsonObject json) {
            this.json = json;
        }

        public JsonObject getJson() {
            return json;
        }

        public boolean isBeeJsonModelsEnabled() {
            return Boolean.TRUE.equals(getBeeJsonModelsEnabledSetting());
        }

        public Boolean getBeeJsonModelsEnabledSetting() {
            return getBooleanSetting("enableBeeJsonModels");
        }

        public JsonObject getObjectSetting(String key) {
            return json.has(key) && json.get(key)
                .isJsonObject() ? json.getAsJsonObject(key) : null;
        }

        public static Integer parseColor(JsonElement element) {
            if (element == null || !element.isJsonPrimitive()) return null;
            try {
                var primitive = element.getAsJsonPrimitive();
                if (primitive.isNumber()) return primitive.getAsInt() & 0xFFFFFF;
                if (!primitive.isString()) return null;
                String value = primitive.getAsString()
                    .trim();
                if (value.startsWith("#")) value = value.substring(1);
                if (value.startsWith("0x") || value.startsWith("0X")) value = value.substring(2);
                return Integer.parseUnsignedInt(value, 16) & 0xFFFFFF;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        public Boolean getBooleanSetting(String key) {
            if (!json.has(key) || !json.get(key)
                .isJsonPrimitive()) {
                return null;
            }

            if (!json.getAsJsonPrimitive(key)
                .isBoolean()) {
                return null;
            }
            return json.getAsJsonPrimitive(key)
                .getAsBoolean();
        }
    }
}
