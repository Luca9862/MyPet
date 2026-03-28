import 'package:hive/hive.dart';

part 'visit.g.dart';

@HiveType(typeId: 2)
class Visit extends HiveObject {
  @HiveField(0)
  String id;

  @HiveField(1)
  String description;

  @HiveField(2)
  String date;

  Visit({
    required this.id,
    required this.description,
    required this.date,
  });
}
