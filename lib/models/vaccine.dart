import 'package:hive/hive.dart';

part 'vaccine.g.dart';

@HiveType(typeId: 1)
class Vaccine extends HiveObject {
  @HiveField(0)
  String id;

  @HiveField(1)
  String name;

  @HiveField(2)
  String date;

  @HiveField(3)
  String recallDate;

  Vaccine({
    required this.id,
    required this.name,
    required this.date,
    this.recallDate = '',
  });
}
