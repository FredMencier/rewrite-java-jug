package org.refactor.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

public class RefactorTemporalAnnotationTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipes(new RefactorTemporalAnnotation())
                .parser(JavaParser.fromJavaVersion()
                        .classpath("jakarta.persistence-api"));
    }

    @Test
    void shouldRemoveTemporalAnnotationAndUseGoodType() {
        rewriteRun(
                //language=java
                java(
                        """
                                package org.refactor.model;
                                
                                import java.util.Date;
                                import jakarta.persistence.Temporal;
                                import jakarta.persistence.TemporalType;
                                import jakarta.persistence.Entity;
                                import jakarta.persistence.Table;
                                
                                @Entity
                                @Table(name = "some_entity")
                                public class MultiTemporalEntity {
                                    @Temporal(TemporalType.DATE)
                                    private Date dateField;
                                }
                                """,
                        """
                                package org.refactor.model;
                                
                                import jakarta.persistence.Entity;
                                import jakarta.persistence.Table;
                                
                                import java.time.LocalDate;
                                
                                @Entity
                                @Table(name = "some_entity")
                                public class MultiTemporalEntity {
                                    private LocalDate dateField;
                                }
                                """
                )
        );
    }
}
