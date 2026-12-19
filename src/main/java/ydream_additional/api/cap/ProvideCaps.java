/*
 * Marks a type as providing certain capability classes.
 * Used with ProvidedCapsHelper to discover capabilities.
 */
package ydream_additional.api.cap;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ProvideCaps {

    Class<?> value();
}
