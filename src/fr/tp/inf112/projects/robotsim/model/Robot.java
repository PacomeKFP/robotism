package fr.tp.inf112.projects.robotsim.model;

import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.canvas.model.impl.RGBColor;
import fr.tp.inf112.projects.robotsim.model.motion.Motion;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Robot extends Component {

    private static final long serialVersionUID = -1218857231970296747L;

    private static final Style STYLE = new ComponentStyle(RGBColor.GREEN, RGBColor.BLACK, 3.0f, null);

    private static final Style BLOCKED_STYLE =
            new ComponentStyle(RGBColor.RED, RGBColor.BLACK, 3.0f, new float[] {4.0f});

    private final Battery battery;

    private int speed;

    private List<Component> targetComponents;

    private transient Iterator<Component> targetComponentsIterator;

    private Component currTargetComponent;

    private transient Iterator<Position> currentPathPositionsIter;

    private transient boolean blocked;

    private Position memorizedTargetPosition;

    private final FactoryPathFinder pathFinder;

    public Robot(
            final Factory factory,
            final FactoryPathFinder pathFinder,
            final CircularShape shape,
            final Battery battery,
            final String name) {
        super(factory, shape, name);

        this.pathFinder = pathFinder;

        this.battery = battery;

        targetComponents = new ArrayList<>();
        currTargetComponent = null;
        currentPathPositionsIter = null;
        speed = 5;
        blocked = false;
        memorizedTargetPosition = null;
    }

    @Override
    public String toString() {
        return super.toString() + " battery=" + battery + "]";
    }

    protected int getSpeed() {
        return speed;
    }

    protected void setSpeed(final int speed) {
        this.speed = speed;
    }

    public Position getMemorizedTargetPosition() {
        return memorizedTargetPosition;
    }

    private List<Component> getTargetComponents() {
        if (targetComponents == null) {
            targetComponents = new ArrayList<>();
        }

        return targetComponents;
    }

    public boolean addTargetComponent(final Component targetComponent) {
        return getTargetComponents().add(targetComponent);
    }

    public boolean removeTargetComponent(final Component targetComponent) {
        return getTargetComponents().remove(targetComponent);
    }

    @Override
    public boolean isMobile() {
        return true;
    }

    @Override
    public boolean behave() {
        if (getTargetComponents().isEmpty()) {
            return false;
        }

        if (currTargetComponent == null || hasReachedCurrentTarget()) {
            currTargetComponent = nextTargetComponentToVisit();

            computePathToCurrentTargetComponent();
        }

        return moveToNextPathPosition() != 0;
    }

    private Component nextTargetComponentToVisit() {
        if (targetComponentsIterator == null || !targetComponentsIterator.hasNext()) {
            targetComponentsIterator = getTargetComponents().iterator();
        }

        return targetComponentsIterator.hasNext() ? targetComponentsIterator.next() : null;
    }

    private int moveToNextPathPosition() {
        final Motion motion = computeMotion();

        final int displacement = motion == null ? 0 : motion.moveToTarget();

        if (displacement != 0) {
            notifyObservers();
        }

        boolean isLocked = isLivelyLocked();
        if (isLocked) {
            final Component otherComponent = (Robot)
                    getFactory().getMobileComponentAt(memorizedTargetPosition, this);

            Position newPosition =
                    findFreeNeighbouringPosition(getPosition(), memorizedTargetPosition);

            // Affichage détaillé des informations sur l'interblocage
            System.out.println("=== DÉTECTION D'INTERBLOCAGE ===");
            System.out.println("Robot bloqué: " + getName());
            System.out.println("  Position actuelle: " + getPosition());
            System.out.println("  Position cible mémorisée: " + memorizedTargetPosition);

            if (otherComponent != null && otherComponent instanceof Robot) {
                Robot otherRobot = (Robot) otherComponent;
                System.out.println("Robot bloquant: " + otherRobot.getName());
                System.out.println("  Position du robot bloquant: " + otherRobot.getPosition());
                System.out.println("  Position cible mémorisée du robot bloquant: " + otherRobot.getMemorizedTargetPosition());
                System.out.println("  Vitesse du robot bloquant: " + otherRobot.getSpeed());
                System.out.println("  État du robot bloquant (bloqué): " + otherRobot.blocked);
            }

            System.out.println("Solution: recherche d'une position libre adjacente");
            System.out.println("  Nouvelle position cible: " + newPosition);
            System.out.println("================================");

            memorizedTargetPosition = newPosition;
            return moveToNextPathPosition();
        }

        return displacement;
    }

    private Position findFreeNeighbouringPosition(Position currentPosition, Position targetPosition) {

        int dx = targetPosition.getxCoordinate() - currentPosition.getxCoordinate();
        int dy = targetPosition.getyCoordinate() - currentPosition.getyCoordinate();
        int stepX = Integer.compare(dx, 0) == 0 ? 1 : 0; // will be -1, 0, or 1
        int stepY = Integer.compare(dy, 0) == 0 ? 1 : 0; // will be -1, 0, or 1

        Position newTargetPosition =
                new Position(
                        currentPosition.getxCoordinate() + stepX, currentPosition.getyCoordinate() + stepY);

        PositionedShape shape =
                new RectangularShape(
                        newTargetPosition.getxCoordinate(), newTargetPosition.getyCoordinate(), 2, 2);

        if (getFactory().hasMobileComponentAt(shape, this))
            return findFreeNeighbouringPosition(currentPosition, newTargetPosition);

        return newTargetPosition;
    }

    private void computePathToCurrentTargetComponent() {
        final List<Position> currentPathPositions = pathFinder.findPath(this, currTargetComponent);
        currentPathPositionsIter = currentPathPositions.iterator();
    }

    private Motion computeMotion() {
        if (!currentPathPositionsIter.hasNext()) {

            // There is no free path to the target
            blocked = true;

            return null;
        }

        final Position targetPosition = getTargetPosition();
        final PositionedShape shape =
                new RectangularShape(
                        targetPosition.getxCoordinate(), targetPosition.getyCoordinate(), 2, 2);

        // If there is another robot, memorize the target position for the next run
        if (getFactory().hasMobileComponentAt(shape, this)) {
            this.memorizedTargetPosition = targetPosition;

            return null;
        }

        // Reset the memorized position
        this.memorizedTargetPosition = null;

        return new Motion(getPosition(), targetPosition);
    }

    private Position getTargetPosition() {
        // If a target position was memorized, it means that the robot was blocked during the last
        // iteration
        // so it waited for another robot to pass. So try to move to this memorized position otherwise
        // move to
        // the next position from the path
        return this.memorizedTargetPosition == null
                ? currentPathPositionsIter.next()
                : this.memorizedTargetPosition;
    }

    public boolean isLivelyLocked() {
        if (memorizedTargetPosition == null) {
            return false;
        }

        final Component otherComponent =
                getFactory().getMobileComponentAt(memorizedTargetPosition, this);

        if (otherComponent instanceof Robot) {
            return getPosition().equals(((Robot) otherComponent).getMemorizedTargetPosition());
        }

        return false;
    }

    private boolean hasReachedCurrentTarget() {
        return getPositionedShape().overlays(currTargetComponent.getPositionedShape());
    }

    @Override
    public boolean canBeOverlayed(final PositionedShape shape) {
        return true;
    }

    @Override
    public Style getStyle() {
        return blocked ? BLOCKED_STYLE : STYLE;
    }
}
