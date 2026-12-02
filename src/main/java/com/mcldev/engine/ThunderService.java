package com.mcldev.engine;

import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ThunderService {

    // OpenCV constants
    private static final int CV_8UC3 = 16;
    private static final int CV_8UC4 = 24;

    private Pointer engine;

    // Operation IDs matching OpId enum in C++
    private static final Map<String, Integer> OP_IDS = new HashMap<>();
    static {
        OP_IDS.put("CONVERT_SCALE_ABS", 1);
        OP_IDS.put("GAUSSIAN_BLUR", 2);
        OP_IDS.put("CVT_COLOR", 3);
        OP_IDS.put("RESIZE", 4);
        OP_IDS.put("THRESHOLD", 5);
        OP_IDS.put("FLIP", 6);
    }

    public static class OperationCommand {
        public String name;
        public int opId;
        public Map<String, Double> params = new HashMap<>();

        public OperationCommand(String name, int opId) {
            this.name = name;
            this.opId = opId;
        }
    }

    public ThunderService() {
    }

    public void initialize() {
        if (engine == null) {
            engine = ThunderLibrary.INSTANCE.thunder_create_engine();
            if (engine != null) {
                ThunderLibrary.INSTANCE.thunder_init(engine);
                System.out.println("Thunder engine initialized.");
            } else {
                System.err.println("Failed to create Thunder engine.");
            }
        }
    }

    public void shutdown() {
        if (engine != null) {
            ThunderLibrary.INSTANCE.thunder_destroy_engine(engine);
            engine = null;
            System.out.println("Thunder engine shut down.");
        }
    }

    /**
     * Parses a highly constrained MVP Lua script to extract operations and number parameters.
     * Expects syntax like: GAUSSIAN_BLUR({ksizeX=15, ksizeY=15})
     */
    public List<OperationCommand> parseLuaScript(String script) {
        List<OperationCommand> commands = new ArrayList<>();
        if (script == null) return commands;
        
        Pattern opPattern = Pattern.compile("([A-Z_]+)\\s*\\(\\{([^}]*)\\}\\)");
        Matcher opMatcher = opPattern.matcher(script);
        
        while (opMatcher.find()) {
            String opName = opMatcher.group(1);
            String paramsStr = opMatcher.group(2);
            
            Integer opId = OP_IDS.get(opName);
            if (opId != null) {
                OperationCommand cmd = new OperationCommand(opName, opId);
                
                Pattern paramPattern = Pattern.compile("([a-zA-Z0-9_]+)\\s*=\\s*([0-9.]+)");
                Matcher paramMatcher = paramPattern.matcher(paramsStr);
                while (paramMatcher.find()) {
                    String key = paramMatcher.group(1);
                    double val = Double.parseDouble(paramMatcher.group(2));
                    cmd.params.put(key, val);
                }
                commands.add(cmd);
            } else {
                System.err.println("Warning: Unknown operation in script: " + opName);
            }
        }
        return commands;
    }

    /**
     * Single image convenience execution.
     */
    public Image executeScript(Image inputImage, String scriptContent) {
        if (inputImage == null) return null;
        List<Image> res = executeScriptOnBatch(Collections.singletonList(inputImage), scriptContent);
        return res.isEmpty() ? null : res.get(0);
    }

    /**
     * Executes a parsed sequence of operations on an entire batch of images simultaneously.
     * Passes all images together to Thunder engine.
     */
    public List<Image> executeScriptOnBatch(List<Image> inputImages, String scriptContent) {
        if (engine == null || inputImages == null || inputImages.isEmpty()) {
            return Collections.emptyList();
        }

        List<OperationCommand> commands = parseLuaScript(scriptContent);
        if (commands.isEmpty()) {
            return new ArrayList<>(inputImages);
        }

        int count = inputImages.size();
        Pointer[] imgPtrs = new Pointer[count];
        List<ByteBuffer> directBuffers = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            Image img = inputImages.get(i);
            int width = (int) img.getWidth();
            int height = (int) img.getHeight();
            int channels = 4;
            int type = CV_8UC4;
            ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * channels);
            PixelReader pixelReader = img.getPixelReader();
            pixelReader.getPixels(0, 0, width, height, PixelFormat.getByteBgraInstance(), buffer, width * channels);
            directBuffers.add(buffer);

            Pointer ptr = ThunderLibrary.INSTANCE.thunder_import_image(engine, buffer, height, width, type, width * channels);
            imgPtrs[i] = ptr;
        }

        List<Image> results = new ArrayList<>(count);

        try {
            for (int opIdx = 0; opIdx < commands.size(); opIdx++) {
                OperationCommand cmd = commands.get(opIdx);
                int paramCount = cmd.params.size();
                String[] keys = new String[paramCount];
                double[] values = new double[paramCount];

                int pIdx = 0;
                for (Map.Entry<String, Double> entry : cmd.params.entrySet()) {
                    keys[pIdx] = entry.getKey();
                    values[pIdx] = entry.getValue();
                    pIdx++;
                }

                long handleId = ThunderLibrary.INSTANCE.thunder_dispatch_batch(engine, imgPtrs, count, cmd.opId, keys, values, paramCount);
                if (handleId == 0) {
                    System.err.println("Failed to dispatch batch for op: " + cmd.name);
                    break;
                }

                // If this is the final operation, retrieve all output images
                if (opIdx == commands.size() - 1) {
                    PointerByReference outData = new PointerByReference();
                    IntByReference outRows = new IntByReference();
                    IntByReference outCols = new IntByReference();
                    IntByReference outType = new IntByReference();
                    LongByReference outStep = new LongByReference();

                    for (int i = 0; i < count; i++) {
                        boolean ok = ThunderLibrary.INSTANCE.thunder_get_batch_item_pixels(engine, handleId, i, outData, outRows, outCols, outType, outStep);
                        if (ok) {
                            Pointer pixelPtr = outData.getValue();
                            int resHeight = outRows.getValue();
                            int resWidth = outCols.getValue();
                            long resStep = outStep.getValue();
                            int resType = outType.getValue();

                            if (resType == CV_8UC4) {
                                ByteBuffer resBuffer = pixelPtr.getByteBuffer(0, resStep * resHeight);
                                WritableImage outFxImage = new WritableImage(resWidth, resHeight);
                                PixelWriter pixelWriter = outFxImage.getPixelWriter();
                                pixelWriter.setPixels(0, 0, resWidth, resHeight, PixelFormat.getByteBgraInstance(), resBuffer, (int) resStep);
                                results.add(outFxImage);
                            }
                        } else {
                            System.err.println("Failed to get pixels for batch item " + i);
                        }
                    }
                } else {
                    // For intermediate operations, wait for the entire batch to complete before dispatching the next op
                    PointerByReference dummyData = new PointerByReference();
                    IntByReference dummyRows = new IntByReference();
                    IntByReference dummyCols = new IntByReference();
                    IntByReference dummyType = new IntByReference();
                    LongByReference dummyStep = new LongByReference();
                    ThunderLibrary.INSTANCE.thunder_get_batch_item_pixels(engine, handleId, 0, dummyData, dummyRows, dummyCols, dummyType, dummyStep);
                }
            }
        } finally {
            ThunderLibrary.INSTANCE.thunder_end_run(engine);
            for (Pointer ptr : imgPtrs) {
                if (ptr != null) {
                    ThunderLibrary.INSTANCE.thunder_destroy_image(ptr);
                }
            }
        }

        return results;
    }
}
