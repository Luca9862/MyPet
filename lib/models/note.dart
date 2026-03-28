import 'package:hive/hive.dart';

part 'note.g.dart';

@HiveType(typeId: 3)
class Note extends HiveObject {
  @HiveField(0)
  String id;

  @HiveField(1)
  String title;

  @HiveField(2)
  String date;

  @HiveField(3)
  String body;

  Note({
    required this.id,
    required this.title,
    required this.date,
    this.body = '',
  });
}
