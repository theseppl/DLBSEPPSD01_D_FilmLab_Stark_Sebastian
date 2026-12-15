package de.filmlab.recipe;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Entwicklungsrezept.
 * Jedes Objekt dieser Klasse entspricht einer Zeile der Tabelle recipe.
 * Die Spalten legt die Flyway-Migration V1 fest, diese Klasse muss dazu passen.
 */
// Entity heißt, JPA verwaltet die Objekte dieser Klasse und speichert sie in einer Tabelle.
@Entity
@Table(name = "recipe")
public class Recipe {

	// Schlüssel der Zeile. Die Datenbank vergibt ihn beim Speichern selbst (Identity-Spalte).
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Bezeichnung des Rezepts. Sie darf nicht leer sein und hat höchstens 200 Zeichen wie in der Tabelle.
	@Column(name = "name", nullable = false, length = 200)
	private String name;

	// Zeitpunkt der Anlage. Hibernate schreibt jede Spalte beim Speichern mit, deshalb setzt die Klasse den Wert selbst.
	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	// JPA braucht einen Konstruktor ohne Parameter, um Objekte aus Zeilen zu erzeugen. Im eigenen Code nutzen wir ihn nicht.
	protected Recipe() {
	}

	// Legt ein neues Rezept an. Die id bleibt leer, bis das Rezept gespeichert ist.
	public Recipe(String name) {
		this.name = name;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
