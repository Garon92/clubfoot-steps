package app.clubfootsteps.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import app.clubfootsteps.domain.BraceEvent
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.GoalChange

/** Plain SQLite storage: one row per state change, one row per goal change. */
class TrackerDb(context: Context) : SQLiteOpenHelper(context, "tracker.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE events (id TEXT PRIMARY KEY NOT NULL, at INTEGER NOT NULL, state INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX events_at ON events(at)")
        db.execSQL("CREATE TABLE goals (from_day INTEGER PRIMARY KEY NOT NULL, minutes INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun loadEvents(): List<BraceEvent> =
        readableDatabase.rawQuery("SELECT id, at, state FROM events ORDER BY at, id", null).use { c ->
            buildList {
                while (c.moveToNext()) add(BraceEvent(c.getString(0), c.getLong(1), BraceState.fromCode(c.getInt(2))))
            }
        }

    fun loadGoals(): List<GoalChange> =
        readableDatabase.rawQuery("SELECT from_day, minutes FROM goals ORDER BY from_day", null).use { c ->
            buildList {
                while (c.moveToNext()) add(GoalChange(c.getLong(0), c.getInt(1)))
            }
        }

    /** Writes only the difference between [old] and [new]. */
    fun applyEventChanges(old: List<BraceEvent>, new: List<BraceEvent>) {
        val oldById = old.associateBy { it.id }
        val newIds = new.mapTo(HashSet()) { it.id }
        writableDatabase.transaction {
            for (id in oldById.keys) {
                if (id !in newIds) delete("events", "id = ?", arrayOf(id))
            }
            for (event in new) {
                if (oldById[event.id] != event) {
                    insertWithOnConflict("events", null, event.toValues(), SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
        }
    }

    fun replaceGoals(goals: List<GoalChange>) {
        writableDatabase.transaction {
            delete("goals", null, null)
            for (goal in goals) {
                insert(
                    "goals",
                    null,
                    ContentValues().apply {
                        put("from_day", goal.fromEpochDay)
                        put("minutes", goal.minutes)
                    },
                )
            }
        }
    }

    fun clear() {
        val db = writableDatabase
        db.delete("events", null, null)
        db.delete("goals", null, null)
    }

    private fun BraceEvent.toValues() = ContentValues().apply {
        put("id", id)
        put("at", at)
        put("state", state.code)
    }
}
