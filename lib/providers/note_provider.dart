import 'package:flutter/foundation.dart';
import 'package:hive/hive.dart';
import 'package:uuid/uuid.dart';
import '../models/note.dart';

class NoteProvider extends ChangeNotifier {
  static const String _boxName = 'notes';
  late Box<Note> _box;

  List<Note> get notes => _box.values.toList();

  Future<void> init() async {
    _box = await Hive.openBox<Note>(_boxName);
  }

  Future<void> addNote({
    required String title,
    required String date,
    String body = '',
  }) async {
    final note = Note(
      id: const Uuid().v4(),
      title: title,
      date: date,
      body: body,
    );
    await _box.add(note);
    notifyListeners();
  }

  Future<void> updateNote(Note note) async {
    await note.save();
    notifyListeners();
  }

  Future<void> deleteNote(Note note) async {
    await note.delete();
    notifyListeners();
  }
}
