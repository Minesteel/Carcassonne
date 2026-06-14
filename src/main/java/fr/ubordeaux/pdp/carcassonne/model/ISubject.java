package fr.ubordeaux.pdp.carcassonne.model;

/**
 * Canonical Subject interface (GoF Observer pattern).
 *
 * <p>A subject maintains a list of {@link IObserver} instances and notifies them whenever its
 * internal state changes by calling {@link #notifyObservers()}. Observers register and unregister
 * via {@link #attach(IObserver)} and {@link #detach(IObserver)}.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface ISubject {

  /**
   * Registers an observer to receive state-change notifications.
   *
   * @param observer the observer to add
   */
  void attach(IObserver observer);

  /**
   * Unregisters a previously registered observer.
   *
   * @param observer the observer to remove
   */
  void detach(IObserver observer);

  /**
   * Notifies all registered observers that the subject's state has changed. Implementations call
   * {@link IObserver#update(ISubject)} on every registered observer.
   */
  void notifyObservers();
}
