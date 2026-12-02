package com.mcldev.engine;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;

import java.nio.ByteBuffer;

public interface ThunderLibrary extends Library {
    // Load the library from the java.library.path or system path
    ThunderLibrary INSTANCE = Native.load("Thunder", ThunderLibrary.class);

    // Lifecycle
    Pointer thunder_create_engine();
    void thunder_destroy_engine(Pointer engine);
    void thunder_init(Pointer engine);

    // Data Handoff
    Pointer thunder_import_image(Pointer engine, ByteBuffer data, int rows, int cols, int type, long step);
    void thunder_destroy_image(Pointer image);

    // Execution
    long thunder_dispatch_op(Pointer engine, Pointer image, int op_id, String[] keys, double[] values, int param_count);
    long thunder_dispatch_batch(Pointer engine, Pointer[] images, int count, int op_id, String[] keys, double[] values, int param_count);

    // Synchronization & Result Retrieval
    boolean thunder_wait_and_get_pixels(Pointer engine, long handle_id, PointerByReference out_data, IntByReference rows, IntByReference cols, IntByReference type, LongByReference step);
    boolean thunder_get_batch_item_pixels(Pointer engine, long handle_id, int item_index, PointerByReference out_data, IntByReference rows, IntByReference cols, IntByReference type, LongByReference step);

    // Cleanup
    void thunder_end_run(Pointer engine);
}
