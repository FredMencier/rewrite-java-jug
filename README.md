## Creation d'un TU basée sur une recette declarative composite se trouvant dans le fichier MyCustomRecipes.yml

```yaml
  - org.openrewrite.java.OrderImports:
      removeUnused: true
  - org.openrewrite.staticanalysis.EqualsAvoidsNull
```
-> MyRecipeTest.java

## Creation d'une recette Refaster-style améliorant le test de liste vide
```java
public class SimplifyTestEmptyList {

    @RecipeDescriptor(
            name = "Replace `list.size() == 0` with `isEmpty()`",
            description = "Replace `list.size() == 0` with `isEmpty()`."
    )
    public static class ReplaceWithIsEmpty {

        @BeforeTemplate
        boolean equalsEmptyList(List<String> list) {
            return list.size() == 0;
        }

        @AfterTemplate
        boolean optimizedMethod(List<String> list) {
            return list.isEmpty();
        }
    }
}
```

->SimplifyTestEmptyListTest

Execution via maven :
```shell
mvn test -Dtest=SimplifyTestEmptyListTest#shouldUseIsEmptyMethod
```