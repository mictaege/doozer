package com.github.mictaege.doozer;

import com.github.mictaege.doozer.DoozerException.ObjectCreationException;
import com.github.mictaege.doozer.DoozerException.ObjectModificationException;
import org.junit.jupiter.api.Test;

import static com.github.mictaege.doozer.Doozer.makeA;
import static com.github.mictaege.doozer.FaultyPerson.Fields.nickName;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DoozerExceptionHandlingTest {

    @Test
    public void shouldHandleExceptionsDuringObjectCreation() {
        assertThrows(ObjectCreationException.class, () -> makeA(FaultyPerson::new));
    }

    @Test
    public void shouldHandleExceptionsDuringObjectModificationn() {
        assertThrows(ObjectModificationException.class, () -> makeA(() -> new FaultyPerson("Sarah", "Klein"),
                p -> p.apply(FaultyPerson::setNickName, "Sa")));
    }

    @Test
    public void shouldHandleExceptionsIfFieldIsMissing() {
        assertThrows(ObjectModificationException.class, () -> makeA(() -> new FaultyPerson("Sarah", "Klein"),
                p -> p.with(nickName, "Sa")));
    }

}