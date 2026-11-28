# javafx-click-circles

Companion sample for the JavaFX events / properties post on [zlu.github.io](https://zlu.github.io/).

Click empty pane area to add a circle. Click a circle to select it (orange stroke). **Grow** multiplies a shared `DoubleProperty` radius so every bound circle scales. **Clear** unbinds and removes all circles. A status label tracks child count via an `ObservableList` listener.

## Requirements

- JDK 25+ (sample uses JavaFX 25)
- Maven 3.9+

## Run

```sh
mvn javafx:run
```

## Notes

- Circles bind `radiusProperty()` to one `SimpleDoubleProperty`. Grow never walks `getChildren()`.
- Selection is visual only (stroke / fill). Grow always affects all circles.
- Clear calls `radiusProperty().unbind()` before `getChildren().clear()`.
