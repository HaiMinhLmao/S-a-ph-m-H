package com.example;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.NativeInputEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Global Keyboard Remapper for Windows.
 * Maps:
 * - Ctrl + J -> 'h'
 * - Ctrl + Shift + E -> 'H'
 * - Escape (ESC) -> Close the application
 */
public class KeyboardRemapper implements NativeKeyListener {

    private final Robot robot;
    private final ExecutorService executor;
    
    // Guard flag to prevent infinite recursion loop when Robot simulates keystrokes
    private volatile boolean isSimulating = false;
    
    // State flags to track if the key presses were consumed,
    // so we can consume their corresponding key releases.
    private volatile boolean isJConsumed = false;
    private volatile boolean isEConsumed = false;

    public KeyboardRemapper() throws AWTException {
        this.robot = new Robot();
        // Set auto-delay for smoother native OS event processing
        this.robot.setAutoDelay(5);
        // Single threaded executor to offload key simulation from the native event hook thread
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static void main(String[] args) {
        // Disable JNativeHook's verbose logging to keep console clean
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.WARNING);
        logger.setUseParentHandlers(false);

        try {
            System.out.println("==================================================");
            System.out.println("  Khoi chay Keyboard Remapper chay nen...");
            System.out.println("==================================================");
            
            // Register native hook
            GlobalScreen.registerNativeHook();
            
            KeyboardRemapper remapper = new KeyboardRemapper();
            GlobalScreen.addNativeKeyListener(remapper);
            
            System.out.println("Chuong trinh dang hoat dong o che do nen.");
            System.out.println("Huong dan su dung:");
            System.out.println(" - Nhan [Ctrl + J] de nhap ky tu: h");
            System.out.println(" - Nhan [Ctrl + Shift + E] de nhap ky tu: H");
            System.out.println(" - Nhan phim [ESC] (Escape) de thoat chuong trinh.");
            System.out.println("--------------------------------------------------");

            // Register a shutdown hook to cleanly release the native hook upon exit
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                remapper.shutdown();
                System.out.println("Da dong Keyboard Remapper va giai phong phím.");
            }));

        } catch (NativeHookException e) {
            System.err.println("Loi khi dang ky Native Hook: " + e.getMessage());
            System.err.println("Vui long kiem tra quyen truy cap cua ung dung.");
            System.exit(1);
        } catch (AWTException e) {
            System.err.println("Loi khoi tao java.awt.Robot: " + e.getMessage());
            System.exit(1);
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        // If we are currently simulating a keystroke, ignore this event to prevent infinite recursion
        if (isSimulating) {
            return;
        }

        int keyCode = e.getKeyCode();
        int modifiers = e.getModifiers();

        // 1. ESC to Exit program
        if (keyCode == NativeKeyEvent.VC_ESCAPE) {
            System.out.println("Phat hien phim ESC. Dang thoat chuong trinh...");
            exitProgram();
            return;
        }

        // 2. Ctrl + J (Ctrl is down, Shift is NOT down) -> Simulates 'h'
        if (keyCode == NativeKeyEvent.VC_J &&
                (modifiers & NativeInputEvent.CTRL_MASK) != 0 &&
                (modifiers & NativeInputEvent.SHIFT_MASK) == 0) {
            
            e.consume(); // Prevent Ctrl+J from propagating to the active window
            isJConsumed = true;
            typeChar(false); // Type lowercase 'h'
            return;
        }

        // 3. Ctrl + Shift + E -> Simulates 'H'
        if (keyCode == NativeKeyEvent.VC_E &&
                (modifiers & NativeInputEvent.CTRL_MASK) != 0 &&
                (modifiers & NativeInputEvent.SHIFT_MASK) != 0) {
            
            e.consume(); // Prevent Ctrl+Shift+E from propagating to the active window
            isEConsumed = true;
            typeChar(true); // Type uppercase 'H'
            return;
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        if (isSimulating) {
            return;
        }

        int keyCode = e.getKeyCode();

        // Consume release events corresponding to consumed press events
        if (keyCode == NativeKeyEvent.VC_J && isJConsumed) {
            e.consume();
            isJConsumed = false;
        } else if (keyCode == NativeKeyEvent.VC_E && isEConsumed) {
            e.consume();
            isEConsumed = false;
        }
    }

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {
        // Unused but required by NativeKeyListener interface
    }

    /**
     * Types character 'h' or 'H' asynchronously while temporarily managing modifier states.
     * @param upper True to type uppercase 'H', False to type lowercase 'h'
     */
    private void typeChar(boolean upper) {
        executor.submit(() -> {
            isSimulating = true;
            try {
                // 1. Release Ctrl programmatically (so OS doesn't see Ctrl+H)
                robot.keyRelease(KeyEvent.VK_CONTROL);
                Thread.sleep(15); // Brief wait to let OS process the release

                if (upper) {
                    // Ensure Shift is pressed down to force uppercase 'H'
                    robot.keyPress(KeyEvent.VK_SHIFT);
                    Thread.sleep(5);
                    robot.keyPress(KeyEvent.VK_H);
                    robot.keyRelease(KeyEvent.VK_H);
                    robot.keyRelease(KeyEvent.VK_SHIFT);
                } else {
                    // Ensure Shift is released to force lowercase 'h'
                    robot.keyRelease(KeyEvent.VK_SHIFT);
                    Thread.sleep(5);
                    robot.keyPress(KeyEvent.VK_H);
                    robot.keyRelease(KeyEvent.VK_H);
                }

                Thread.sleep(15);
                // 2. Re-press Ctrl programmatically since the user is physically holding it
                robot.keyPress(KeyEvent.VK_CONTROL);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                isSimulating = false;
            }
        });
    }

    private void exitProgram() {
        // Exit asynchronously to avoid blocking the native event thread
        new Thread(() -> {
            System.exit(0);
        }).start();
    }

    public void shutdown() {
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException e) {
            // Silently ignore during shutdown
        }
        executor.shutdown();
    }
}
