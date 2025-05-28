package com.example.se.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.se.data.model.LocationEntity;
import com.google.android.libraries.places.api.model.Place;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LocationDao_Impl implements LocationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LocationEntity> __insertionAdapterOfLocationEntity;

  private final EntityInsertionAdapter<LocationEntity> __insertionAdapterOfLocationEntity_1;

  private final EntityDeletionOrUpdateAdapter<LocationEntity> __updateAdapterOfLocationEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeactivateLocation;

  public LocationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLocationEntity = new EntityInsertionAdapter<LocationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `locations` (`id`,`placeId`,`placeName`,`placeBusinessStatus`,`placeAddress`,`placeTypes`,`placeLatitude`,`placeLongitude`,`updatedBy`,`category`,`description`,`status`,`source`,`kecamatan`,`validFrom`,`validTo`,`isActive`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getPlaceId());
        statement.bindString(3, entity.getPlaceName());
        statement.bindString(4, __BusinessStatus_enumToString(entity.getPlaceBusinessStatus()));
        statement.bindString(5, entity.getPlaceAddress());
        statement.bindString(6, entity.getPlaceTypes());
        if (entity.getPlaceLatitude() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getPlaceLatitude());
        }
        if (entity.getPlaceLongitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getPlaceLongitude());
        }
        statement.bindString(9, entity.getUpdatedBy());
        statement.bindString(10, entity.getCategory());
        statement.bindString(11, entity.getDescription());
        statement.bindString(12, entity.getStatus());
        statement.bindString(13, entity.getSource());
        statement.bindString(14, entity.getKecamatan());
        statement.bindLong(15, entity.getValidFrom());
        if (entity.getValidTo() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getValidTo());
        }
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(17, _tmp);
      }
    };
    this.__insertionAdapterOfLocationEntity_1 = new EntityInsertionAdapter<LocationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `locations` (`id`,`placeId`,`placeName`,`placeBusinessStatus`,`placeAddress`,`placeTypes`,`placeLatitude`,`placeLongitude`,`updatedBy`,`category`,`description`,`status`,`source`,`kecamatan`,`validFrom`,`validTo`,`isActive`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getPlaceId());
        statement.bindString(3, entity.getPlaceName());
        statement.bindString(4, __BusinessStatus_enumToString(entity.getPlaceBusinessStatus()));
        statement.bindString(5, entity.getPlaceAddress());
        statement.bindString(6, entity.getPlaceTypes());
        if (entity.getPlaceLatitude() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getPlaceLatitude());
        }
        if (entity.getPlaceLongitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getPlaceLongitude());
        }
        statement.bindString(9, entity.getUpdatedBy());
        statement.bindString(10, entity.getCategory());
        statement.bindString(11, entity.getDescription());
        statement.bindString(12, entity.getStatus());
        statement.bindString(13, entity.getSource());
        statement.bindString(14, entity.getKecamatan());
        statement.bindLong(15, entity.getValidFrom());
        if (entity.getValidTo() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getValidTo());
        }
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(17, _tmp);
      }
    };
    this.__updateAdapterOfLocationEntity = new EntityDeletionOrUpdateAdapter<LocationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `locations` SET `id` = ?,`placeId` = ?,`placeName` = ?,`placeBusinessStatus` = ?,`placeAddress` = ?,`placeTypes` = ?,`placeLatitude` = ?,`placeLongitude` = ?,`updatedBy` = ?,`category` = ?,`description` = ?,`status` = ?,`source` = ?,`kecamatan` = ?,`validFrom` = ?,`validTo` = ?,`isActive` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getPlaceId());
        statement.bindString(3, entity.getPlaceName());
        statement.bindString(4, __BusinessStatus_enumToString(entity.getPlaceBusinessStatus()));
        statement.bindString(5, entity.getPlaceAddress());
        statement.bindString(6, entity.getPlaceTypes());
        if (entity.getPlaceLatitude() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getPlaceLatitude());
        }
        if (entity.getPlaceLongitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getPlaceLongitude());
        }
        statement.bindString(9, entity.getUpdatedBy());
        statement.bindString(10, entity.getCategory());
        statement.bindString(11, entity.getDescription());
        statement.bindString(12, entity.getStatus());
        statement.bindString(13, entity.getSource());
        statement.bindString(14, entity.getKecamatan());
        statement.bindLong(15, entity.getValidFrom());
        if (entity.getValidTo() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getValidTo());
        }
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(17, _tmp);
        statement.bindLong(18, entity.getId());
      }
    };
    this.__preparedStmtOfDeactivateLocation = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "      UPDATE locations\n"
                + "      SET isActive = 0,\n"
                + "          validTo = ?\n"
                + "      WHERE placeId = ?\n"
                + "        AND isActive = 1\n"
                + "    ";
        return _query;
      }
    };
  }

  @Override
  public Object insertLocations(final List<LocationEntity> locations,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLocationEntity.insert(locations);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertLocation(final LocationEntity location,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfLocationEntity_1.insertAndReturnId(location);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLocation(final LocationEntity location,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfLocationEntity.handle(location);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deactivateLocation(final String placeId, final long timestamp,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeactivateLocation.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, timestamp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, placeId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeactivateLocation.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllLocations(final Continuation<? super List<LocationEntity>> $completion) {
    final String _sql = "SELECT * FROM locations";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LocationEntity>>() {
      @Override
      @NonNull
      public List<LocationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<LocationEntity> _result = new ArrayList<LocationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocationEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLocationCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM locations";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLocationByPlaceId(final String placeId,
      final Continuation<? super LocationEntity> $completion) {
    final String _sql = "SELECT * FROM locations WHERE placeId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, placeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<LocationEntity>() {
      @Override
      @Nullable
      public LocationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final LocationEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _result = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLocationById(final String placeId,
      final Continuation<? super LocationEntity> $completion) {
    final String _sql = "SELECT * FROM locations WHERE placeId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, placeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<LocationEntity>() {
      @Override
      @Nullable
      public LocationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final LocationEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _result = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveLocations(final Continuation<? super List<LocationEntity>> $completion) {
    final String _sql = "SELECT * FROM locations WHERE isActive = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LocationEntity>>() {
      @Override
      @NonNull
      public List<LocationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<LocationEntity> _result = new ArrayList<LocationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocationEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getHistoryByPlaceId(final String placeId,
      final Continuation<? super List<LocationEntity>> $completion) {
    final String _sql = "SELECT * FROM locations WHERE placeId = ? AND isActive = 0 ORDER BY validTo DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, placeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LocationEntity>>() {
      @Override
      @NonNull
      public List<LocationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<LocationEntity> _result = new ArrayList<LocationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocationEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLocationsInBounds(final double minLat, final double maxLat, final double minLng,
      final double maxLng, final int limit,
      final Continuation<? super List<LocationEntity>> $completion) {
    final String _sql = "\n"
            + "    SELECT * FROM locations \n"
            + "    WHERE isActive = 1 \n"
            + "    AND placeLatitude BETWEEN ? AND ? \n"
            + "    AND placeLongitude BETWEEN ? AND ?\n"
            + "    LIMIT ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 5);
    int _argIndex = 1;
    _statement.bindDouble(_argIndex, minLat);
    _argIndex = 2;
    _statement.bindDouble(_argIndex, maxLat);
    _argIndex = 3;
    _statement.bindDouble(_argIndex, minLng);
    _argIndex = 4;
    _statement.bindDouble(_argIndex, maxLng);
    _argIndex = 5;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LocationEntity>>() {
      @Override
      @NonNull
      public List<LocationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlaceId = CursorUtil.getColumnIndexOrThrow(_cursor, "placeId");
          final int _cursorIndexOfPlaceName = CursorUtil.getColumnIndexOrThrow(_cursor, "placeName");
          final int _cursorIndexOfPlaceBusinessStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "placeBusinessStatus");
          final int _cursorIndexOfPlaceAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "placeAddress");
          final int _cursorIndexOfPlaceTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "placeTypes");
          final int _cursorIndexOfPlaceLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLatitude");
          final int _cursorIndexOfPlaceLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "placeLongitude");
          final int _cursorIndexOfUpdatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedBy");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfKecamatan = CursorUtil.getColumnIndexOrThrow(_cursor, "kecamatan");
          final int _cursorIndexOfValidFrom = CursorUtil.getColumnIndexOrThrow(_cursor, "validFrom");
          final int _cursorIndexOfValidTo = CursorUtil.getColumnIndexOrThrow(_cursor, "validTo");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<LocationEntity> _result = new ArrayList<LocationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocationEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlaceId;
            _tmpPlaceId = _cursor.getString(_cursorIndexOfPlaceId);
            final String _tmpPlaceName;
            _tmpPlaceName = _cursor.getString(_cursorIndexOfPlaceName);
            final Place.BusinessStatus _tmpPlaceBusinessStatus;
            _tmpPlaceBusinessStatus = __BusinessStatus_stringToEnum(_cursor.getString(_cursorIndexOfPlaceBusinessStatus));
            final String _tmpPlaceAddress;
            _tmpPlaceAddress = _cursor.getString(_cursorIndexOfPlaceAddress);
            final String _tmpPlaceTypes;
            _tmpPlaceTypes = _cursor.getString(_cursorIndexOfPlaceTypes);
            final Double _tmpPlaceLatitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLatitude)) {
              _tmpPlaceLatitude = null;
            } else {
              _tmpPlaceLatitude = _cursor.getDouble(_cursorIndexOfPlaceLatitude);
            }
            final Double _tmpPlaceLongitude;
            if (_cursor.isNull(_cursorIndexOfPlaceLongitude)) {
              _tmpPlaceLongitude = null;
            } else {
              _tmpPlaceLongitude = _cursor.getDouble(_cursorIndexOfPlaceLongitude);
            }
            final String _tmpUpdatedBy;
            _tmpUpdatedBy = _cursor.getString(_cursorIndexOfUpdatedBy);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpKecamatan;
            _tmpKecamatan = _cursor.getString(_cursorIndexOfKecamatan);
            final long _tmpValidFrom;
            _tmpValidFrom = _cursor.getLong(_cursorIndexOfValidFrom);
            final Long _tmpValidTo;
            if (_cursor.isNull(_cursorIndexOfValidTo)) {
              _tmpValidTo = null;
            } else {
              _tmpValidTo = _cursor.getLong(_cursorIndexOfValidTo);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new LocationEntity(_tmpId,_tmpPlaceId,_tmpPlaceName,_tmpPlaceBusinessStatus,_tmpPlaceAddress,_tmpPlaceTypes,_tmpPlaceLatitude,_tmpPlaceLongitude,_tmpUpdatedBy,_tmpCategory,_tmpDescription,_tmpStatus,_tmpSource,_tmpKecamatan,_tmpValidFrom,_tmpValidTo,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __BusinessStatus_enumToString(@NonNull final Place.BusinessStatus _value) {
    switch (_value) {
      case OPERATIONAL: return "OPERATIONAL";
      case CLOSED_TEMPORARILY: return "CLOSED_TEMPORARILY";
      case CLOSED_PERMANENTLY: return "CLOSED_PERMANENTLY";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private Place.BusinessStatus __BusinessStatus_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "OPERATIONAL": return Place.BusinessStatus.OPERATIONAL;
      case "CLOSED_TEMPORARILY": return Place.BusinessStatus.CLOSED_TEMPORARILY;
      case "CLOSED_PERMANENTLY": return Place.BusinessStatus.CLOSED_PERMANENTLY;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
