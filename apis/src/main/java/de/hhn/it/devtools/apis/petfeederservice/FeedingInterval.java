package de.hhn.it.devtools.apis.petfeederservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FeedingInterval implements Serializable {

  private static final Logger log = LoggerFactory.getLogger(FeedingInterval.class);
  @Serial
  private static final long serialVersionUID = 1L;
  private final List<LocalTime> feedingTimesOfInterval;
  private int amountOfFoodPerIntervalStep;

  public FeedingInterval() {
    this.feedingTimesOfInterval = new ArrayList<>();
    this.amountOfFoodPerIntervalStep = 0;
    log.info("FeedingInterval initialized with empty feeding times and amount of food set to 0.");
  }

  public int getAmountOfFoodPerIntervalStep() {
    return amountOfFoodPerIntervalStep;
  }
  public long getIntervalDefinition() {
    LocalTime firstTime = feedingTimesOfInterval.getFirst();
    LocalTime secondTime = feedingTimesOfInterval.get(1);
    return Duration.between(firstTime, secondTime).toMinutes();
  }

  public List<LocalTime> getFeedingTimesOfInterval() {
    return feedingTimesOfInterval;
  }
  public void setFeedingTimesOfInterval(List<LocalTime> feedingTimesOfInterval) {
    this.feedingTimesOfInterval.clear();
    this.feedingTimesOfInterval.addAll(feedingTimesOfInterval);
  }
  public void setAmountOfFoodPerIntervalStep(int amountOfFoodPerIntervalStep) {
    if (amountOfFoodPerIntervalStep > 0) {
      this.amountOfFoodPerIntervalStep = amountOfFoodPerIntervalStep;
    }
  }
  public boolean isDefined() {
    return !feedingTimesOfInterval.isEmpty() && amountOfFoodPerIntervalStep > 0;
  }

  public void deleteFeedingInterval() {
    feedingTimesOfInterval.clear();
    log.info("FeedingInterval cleared.");
  }
}


