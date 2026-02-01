package io.github.vishalmysore.fraud.debug;

import com.t4a.JsonUtils;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class JsonUtilsRepro {

    // Test class with wrapper and primitive
    @SuppressWarnings("unused")
    private static class TestWrapper {
        private Double doubleWrapper;
        private double doublePrim;
    }

    public static void main(String[] args) {
        System.out.println("=== Debugging JsonUtils ===");
        try {
            JsonUtils utils = new JsonUtils();

            // Get the two methods via reflection
            Method getObjectMethod = JsonUtils.class.getDeclaredMethod("getObject", Field.class);
            getObjectMethod.setAccessible(true);

            Method getJsonObjectMethod = JsonUtils.class.getDeclaredMethod("getJsonObject", Field.class);
            getJsonObjectMethod.setAccessible(true);

            Field wrapperField = TestWrapper.class.getDeclaredField("doubleWrapper");
            Field primField = TestWrapper.class.getDeclaredField("doublePrim");

            System.out.println("\n--- Testing getObject (The one you tested) ---");
            try {
                JSONObject res = (JSONObject) getObjectMethod.invoke(utils, wrapperField);
                System.out.println("Double Wrapper: " + (res != null ? res.getString("fieldType") : "null"));
            } catch (Exception e) {
                System.out.println("Double Wrapper: CRASHED " + e.getMessage());
            }

            System.out.println("\n--- Testing getJsonObject (The one causing the stack overflow) ---");
            try {
                // This is expected to crash or be wrong for Double wrapper
                JSONObject res = (JSONObject) getJsonObjectMethod.invoke(utils, wrapperField);
                System.out.println("Double Wrapper: " + (res != null ? res.toString() : "null"));
            } catch (Exception e) {
                // It might throw InvocationTargetException wrapping StackOverflow
                System.out.println("Double Wrapper: CRASHED/RECURSED - " + e.getCause());
            }

            try {
                JSONObject res = (JSONObject) getJsonObjectMethod.invoke(utils, primField);
                System.out.println("Double Primitive: " + (res != null ? res.getString("fieldType") : "null"));
            } catch (Exception e) {
                System.out.println("Double Primitive: CRASHED " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
