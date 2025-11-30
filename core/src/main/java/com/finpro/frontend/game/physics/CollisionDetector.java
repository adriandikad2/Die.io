package com.finpro.frontend.game.physics;

import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Entity;
import com.finpro.frontend.game.entities.Shape;

public class CollisionDetector {
    
    public static boolean checkCollision(Entity entity1, Entity entity2) {
        // Calculate distance between centers
        float distance = entity1.getPosition().dst(entity2.getPosition());
        
        // Check if distance is less than sum of radii
        return distance < (entity1.getRadius() + entity2.getRadius());
    }
    
    public static boolean checkCollision(Entity entity, Vector2 point) {
        // Calculate distance between entity center and point
        float distance = entity.getPosition().dst(point);
        
        // Check if distance is less than radius
        return distance < entity.getRadius();
    }
    
    public static Vector2 getCollisionResponse(Entity entity1, Entity entity2) {
        // Calculate collision normal (direction from entity1 to entity2)
        Vector2 normal = new Vector2(entity2.getPosition()).sub(entity1.getPosition()).nor();
        
        // Calculate penetration depth
        float distance = entity1.getPosition().dst(entity2.getPosition());
        float penetration = (entity1.getRadius() + entity2.getRadius()) - distance;
        
        // Return separation vector
        return new Vector2(normal.x * penetration, normal.y * penetration);
    }
    
    public static boolean isPointInShape(Shape shape, Vector2 point) {
        // For circular shapes
        if (shape.getSides() == 0) {
            return checkCollision(shape, point);
        }
        
        // For polygonal shapes, we would implement point-in-polygon algorithm
        // This is a simplified implementation
        return checkCollision(shape, point);
    }
}