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
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import javax.swing.SwingUtilities;

public final class InputController extends MouseAdapter implements KeyListener {

    static final float ROTATE_DEGREES_PER_PIXEL = 0.3f;
    static final float PAN_PER_PIXEL_PER_DISTANCE = 0.0015f;
    static final int MAX_FOCUS_INDEX = 8;
    static final int NO_FOCUS_REQUEST = -1;

    enum Command { TOGGLE_PAUSE, SPEED_UP, SLOW_DOWN, RESET, TOGGLE_LIGHTING, TOGGLE_ORBITS, TOGGLE_HELP }

    private static final Map<Integer, Command> KEY_COMMANDS = Map.ofEntries(
            Map.entry(KeyEvent.VK_SPACE, Command.TOGGLE_PAUSE),
            Map.entry(KeyEvent.VK_R, Command.RESET),
            Map.entry(KeyEvent.VK_L, Command.TOGGLE_LIGHTING),
            Map.entry(KeyEvent.VK_O, Command.TOGGLE_ORBITS),
            Map.entry(KeyEvent.VK_H, Command.TOGGLE_HELP),
            Map.entry(KeyEvent.VK_ADD, Command.SPEED_UP),
            Map.entry(KeyEvent.VK_PLUS, Command.SPEED_UP),
            Map.entry(KeyEvent.VK_EQUALS, Command.SPEED_UP),
            Map.entry(KeyEvent.VK_SUBTRACT, Command.SLOW_DOWN),
            Map.entry(KeyEvent.VK_MINUS, Command.SLOW_DOWN));

    private final Camera camera;
    private final SimulationClock clock;
    private final ViewOptions viewOptions;
    private final CameraFocus focus;
    private final Runnable onExit;

    private PendingInput pending = new PendingInput();
    private int lastMouseX;
    private int lastMouseY;

    public InputController(Scene scene, CameraFocus focus, Runnable onExit) {
        Objects.requireNonNull(scene, "scene");
        this.camera = scene.camera();
        this.clock = scene.clock();
        this.viewOptions = scene.viewOptions();
        this.focus = Objects.requireNonNull(focus, "focus");
        this.onExit = Objects.requireNonNull(onExit, "onExit");
    }

    public void applyPending() {
        PendingInput input = drainPending();
        input.commands.forEach(this::execute);
        applyFocusRequest(input);
        camera.orbit(input.yawDegrees, input.pitchDegrees);
        float panScale = PAN_PER_PIXEL_PER_DISTANCE * camera.getDistance();
        camera.pan(input.panRightPixels * panScale, input.panUpPixels * panScale);
        camera.zoom(input.zoomSteps);
    }

    private void applyFocusRequest(PendingInput input) {
        if (input.focusIndex != NO_FOCUS_REQUEST) {
            focus.focusOn(input.focusIndex);
        }
        if (input.hasPan()) {
            focus.release();
        }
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

    synchronized void requestFocus(int index) {
        pending.focusIndex = index;
    }

    void keyPressed(int keyCode, char keyChar) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            onExit.run();
            return;
        }
        focusIndexFor(keyCode).ifPresent(this::requestFocus);
        commandFor(keyCode, keyChar).ifPresent(this::command);
    }

    static OptionalInt focusIndexFor(int keyCode) {
        for (int base : new int[] {KeyEvent.VK_0, KeyEvent.VK_NUMPAD0}) {
            int index = keyCode - base;
            if (index >= 0 && index <= MAX_FOCUS_INDEX) {
                return OptionalInt.of(index);
            }
        }
        return OptionalInt.empty();
    }

    static Optional<Command> commandFor(int keyCode, char keyChar) {
        if (keyChar == '+') {
            return Optional.of(Command.SPEED_UP);
        }
        if (keyChar == '-') {
            return Optional.of(Command.SLOW_DOWN);
        }
        return Optional.ofNullable(KEY_COMMANDS.get(keyCode));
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
            case TOGGLE_ORBITS -> viewOptions.toggleOrbits();
            case TOGGLE_HELP -> viewOptions.toggleHelp();
            case RESET -> {
                focus.release();
                clock.reset();
                camera.reset();
            }
        }
    }

    private static final class PendingInput {
        private final List<Command> commands = new ArrayList<>();
        private float yawDegrees;
        private float pitchDegrees;
        private float panRightPixels;
        private float panUpPixels;
        private double zoomSteps;
        private int focusIndex = NO_FOCUS_REQUEST;

        private boolean hasPan() {
            return panRightPixels != 0f || panUpPixels != 0f;
        }
    }
}
