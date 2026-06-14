package fr.ubordeaux.pdp.carcassonne.model;

/**
 * Canonical Observer interface (GoF pattern).
 *
 * <p>Concrete observers implement this interface and are registered with an {@link ISubject}. When
 * the subject's state changes, it calls {@link #update(ISubject)} on every registered observer,
 * allowing each observer to pull the state it needs directly from the subject.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IObserver {

  /**
   * Called by the subject when its state has changed.
   *
   * @param subject the subject that triggered the notification; cast to the concrete subject type
   *     (e.g. {@link IGameEngine}) to query its current state
   */
  void update(ISubject subject);
}
