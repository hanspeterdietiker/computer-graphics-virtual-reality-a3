package br.unifacs.a3.sistemasolar.app;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.modelo.SimulationClock;
import br.unifacs.a3.sistemasolar.render.Scene;
import br.unifacs.a3.sistemasolar.render.ViewOptions;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.swing.SwingUtilities;

public final class InputController extends MouseAdapter implements KeyListener {

    static final float ROTATE_DEGREES_PER_PIXEL = 0.3f;
    static final float PAN_PER_PIXEL_PER_DISTANCE = 0.0015f;

    enum Command { TOGGLE_PAUSE, SPEED_UP, SLOW_DOWN, RESET, TOGGLE_LIGHTING }

    private final Camera camera;
    private final SimulationClock clock;
    private final ViewOptions viewOptions;
    private final Runnable onExit;

    private PendingInput pending = new PendingInput();
    private int lastMouseX;
    private int lastMouseY;

    public InputController(Scene scene, Runnable onExit) {
        Objects.requireNonNull(scene, "scene");
        this.camera = scene.camera();
        this.clock = scene.clock();
        this.viewOptions = scene.viewOptions();
        this.onExit = Objects.requireNonNull(onExit, "onExit");
    }

    public void applyPending() {
        PendingInput input = drainPending();
        input.commands.forEach(this::execute);
        camera.orbit(input.yawDegrees, input.pitchDegrees);
        float panScale = PAN_PER_PIXEL_PER_DISTANCE * camera.getDistance();
        camera.pan(input.panRightPixels * panScale, input.panUpPixels * panScale);
        camera.zoom(input.zoomSteps);
    }

    synchronized void rotateDrag(int deltaX, int deltaY) {
        pending.yawDegrees -= deltaX * ROTATE_DEGREES_PER_PIXEL;
        pending.pitchDegrees += deltaY * ROTATE_DEGREES_PER_PIXEL;
    }

    synchronized void panDrag(int deltaX, int deltaY) {
        pending.panRightPixels -= deltaX;
        pending.panUpPixels += deltaY;
    }

    synchronized void wheel(double steps) {
        pending.zoomSteps += steps;
    }

    synchronized void command(Command command) {
        pending.commands.add(command);
    }

    void keyPressed(int keyCode, char keyChar) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            onExit.run();
            return;
        }
        commandFor(keyCode, keyChar).ifPresent(this::command);
    }

    static Optional<Command> commandFor(int keyCode, char keyChar) {
        if (keyCode == KeyEvent.VK_SPACE) {
            return Optional.of(Command.TOGGLE_PAUSE);
        }
        if (keyCode == KeyEvent.VK_L) {
            return Optional.of(Command.TOGGLE_LIGHTING);
        }
        if (keyCode == KeyEvent.VK_R) {
            return Optional.of(Command.RESET);
        }
        if (isSpeedUpKey(keyCode, keyChar)) {
            return Optional.of(Command.SPEED_UP);
        }
        if (isSlowDownKey(keyCode, keyChar)) {
            return Optional.of(Command.SLOW_DOWN);
        }
        return Optional.empty();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        e.getComponent().requestFocusInWindow();
        lastMouseX = e.getX();
        lastMouseY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int deltaX = e.getX() - lastMouseX;
        int deltaY = e.getY() - lastMouseY;
        lastMouseX = e.getX();
        lastMouseY = e.getY();
        if (SwingUtilities.isLeftMouseButton(e)) {
            rotateDrag(deltaX, deltaY);
        } else if (SwingUtilities.isRightMouseButton(e)) {
            panDrag(deltaX, deltaY);
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        wheel(e.getPreciseWheelRotation());
    }

    @Override
    public void keyPressed(KeyEvent e) {
        keyPressed(e.getKeyCode(), e.getKeyChar());
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    private synchronized PendingInput drainPending() {
        PendingInput drained = pending;
        pending = new PendingInput();
        return drained;
    }

    private void execute(Command command) {
        switch (command) {
            case TOGGLE_PAUSE -> clock.togglePause();
            case SPEED_UP -> clock.speedUp();
            case SLOW_DOWN -> clock.slowDown();
            case TOGGLE_LIGHTING -> viewOptions.toggleLighting();
            case RESET -> {
                clock.reset();
                camera.reset();
            }
        }
    }

    private static boolean isSpeedUpKey(int keyCode, char keyChar) {
        return keyChar == '+' || keyCode == KeyEvent.VK_ADD || keyCode == KeyEvent.VK_PLUS
                || keyCode == KeyEvent.VK_EQUALS;
    }

    private static boolean isSlowDownKey(int keyCode, char keyChar) {
        return keyChar == '-' || keyCode == KeyEvent.VK_SUBTRACT || keyCode == KeyEvent.VK_MINUS;
    }

    private static final class PendingInput {
        private final List<Command> commands = new ArrayList<>();
        private float yawDegrees;
        private float pitchDegrees;
        private float panRightPixels;
        private float panUpPixels;
        private double zoomSteps;
    }
}
