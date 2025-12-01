package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import java.io.Serializable;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Battery implements Serializable {

  private static final long serialVersionUID = 5744149485828674046L;

  private float capacity;

  private float level;

  public Battery() {
    this(0);
  }
  
  public Battery(final float capacity) {
    this.capacity = capacity;
    level = capacity;
  }

  public float consume(float energy) {
    level -= energy;

    if (level <= 0) {
      System.err.println("Warning: battery over-consumed!");
    }

    return level;
  }

  public float charge(float energy) {
    level += energy;

    return level;
  }

  @Override
  public String toString() {
    return "Battery [capacity=" + capacity + "]";
  }
}
