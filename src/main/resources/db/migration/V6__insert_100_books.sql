-- Additional authors (V4 already has 6: Orwell, Tolkien, Herbert, Le Guin, Sanderson, Dick)
INSERT INTO authors (first_name, last_name) VALUES
('Jane', 'Austen'),
('Fyodor', 'Dostoevsky'),
('Leo', 'Tolstoy'),
('Mark', 'Twain'),
('Charles', 'Dickens'),
('Ernest', 'Hemingway'),
('Gabriel', 'Garcia Marquez'),
('Haruki', 'Murakami'),
('Franz', 'Kafka'),
('Albert', 'Camus'),
('Arthur', 'Clarke'),
('Isaac', 'Asimov'),
('Ray', 'Bradbury'),
('William', 'Gibson'),
('Stephen', 'King'),
('J.K.', 'Rowling'),
('Douglas', 'Adams'),
('Kurt', 'Vonnegut'),
('John', 'Steinbeck'),
('Oscar', 'Wilde'),
('Mary', 'Shelley'),
('Bram', 'Stoker'),
('H.G.', 'Wells'),
('Jules', 'Verne'),
('Agatha', 'Christie');

-- Additional tags (V4 already has: Fantasy, Sci-Fi, Classic, Adventure, Dystopian, Philosophy)
INSERT INTO tags (name) VALUES
('Horror'),
('Mystery'),
('Romance'),
('Historical Fiction'),
('Thriller'),
('Biography'),
('Young Adult'),
('Humor'),
('Poetry'),
('Non-Fiction');

-- 100 books
INSERT INTO books (title, description, isbn, status) VALUES
('The Great Gatsby', 'A mysterious millionaire throws lavish parties in hopes of reuniting with his lost love in Jazz Age America.', '978-0-001-00001', 'AVAILABLE'),
('Pride and Prejudice', 'Elizabeth Bennet must navigate issues of manners and marriage in Georgian-era England.', '978-0-001-00002', 'AVAILABLE'),
('Moby Dick', 'Captain Ahab pursues the great white whale across the oceans in an obsessive quest for revenge.', '978-0-001-00003', 'AVAILABLE'),
('War and Peace', 'An epic chronicle of Russian society during the Napoleonic Wars, following five aristocratic families.', '978-0-001-00004', 'AVAILABLE'),
('Crime and Punishment', 'A young intellectual commits murder and wrestles with guilt in 19th-century St. Petersburg.', '978-0-001-00005', 'AVAILABLE'),
('The Catcher in the Rye', 'Teenager Holden Caulfield wanders New York City after being expelled from prep school.', '978-0-001-00006', 'AVAILABLE'),
('To Kill a Mockingbird', 'A small-town lawyer defends a black man accused of a crime in the segregated American South.', '978-0-001-00007', 'AVAILABLE'),
('Brave New World', 'A dystopian future where humans are genetically engineered into a rigid caste system.', '978-0-001-00008', 'AVAILABLE'),
('Fahrenheit 451', 'In a future society, firemen burn books instead of putting out fires.', '978-0-001-00009', 'AVAILABLE'),
('The Lord of the Rings', 'A small hobbit must destroy a ring of ultimate power to save all of Middle-earth.', '978-0-001-00010', 'AVAILABLE'),
('Animal Farm', 'Farm animals overthrow their human owner, only to find themselves under a new tyranny.', '978-0-001-00011', 'AVAILABLE'),
('The Odyssey', 'Odysseus battles mythical creatures and angry gods on his ten-year journey home from Troy.', '978-0-001-00012', 'AVAILABLE'),
('Don Quixote', 'A delusional Spanish nobleman sets out with his loyal squire to revive chivalry and right wrongs.', '978-0-001-00013', 'AVAILABLE'),
('The Brothers Karamazov', 'Three brothers confront profound questions of faith, free will, and morality after their fathers murder.', '978-0-001-00014', 'AVAILABLE'),
('One Hundred Years of Solitude', 'The rise and fall of the Buendia family over seven generations in the town of Macondo.', '978-0-001-00015', 'AVAILABLE'),
('The Trial', 'Josef K. is arrested and prosecuted by a nightmarish bureaucracy without ever being told his crime.', '978-0-001-00016', 'AVAILABLE'),
('The Stranger', 'A man shows no emotion at his mothers funeral and later commits a senseless murder under the Algerian sun.', '978-0-001-00017', 'AVAILABLE'),
('The Metamorphosis', 'A traveling salesman wakes up one morning to find himself transformed into a giant insect.', '978-0-001-00018', 'AVAILABLE'),
('Anna Karenina', 'A married aristocrat enters a scandalous affair with a dashing officer in imperial Russia.', '978-0-001-00019', 'AVAILABLE'),
('The Count of Monte Cristo', 'A wrongfully imprisoned sailor escapes and reinvents himself to exact elaborate revenge on his enemies.', '978-0-001-00020', 'AVAILABLE'),
('Les Miserables', 'Ex-convict Jean Valjean is pursued for decades by the relentless Inspector Javert through revolutionary France.', '978-0-001-00021', 'AVAILABLE'),
('Wuthering Heights', 'The passionate and destructive love between Heathcliff and Catherine haunts the Yorkshire moors for generations.', '978-0-001-00022', 'AVAILABLE'),
('Jane Eyre', 'An orphaned governess falls in love with her mysterious employer at Thornfield Hall.', '978-0-001-00023', 'AVAILABLE'),
('Frankenstein', 'A young scientist creates a sentient creature and faces the horrifying consequences of playing God.', '978-0-001-00024', 'AVAILABLE'),
('Dracula', 'Count Dracula travels from Transylvania to Victorian England, bringing an ancient evil with him.', '978-0-001-00025', 'AVAILABLE'),
('The Picture of Dorian Gray', 'A beautiful young man remains eternally youthful while his hidden portrait grows old and monstrous.', '978-0-001-00026', 'AVAILABLE'),
('The Art of War', 'Ancient Chinese military treatise on strategy, tactics, and the philosophy of conflict.', '978-0-001-00027', 'AVAILABLE'),
('Meditations', 'Roman emperor Marcus Aurelius records his personal reflections on Stoic philosophy and self-discipline.', '978-0-001-00028', 'AVAILABLE'),
('Sapiens', 'The sweeping history of humankind from the Stone Age to the present day.', '978-0-001-00029', 'AVAILABLE'),
('A Brief History of Time', 'Stephen Hawking explains the mysteries of the cosmos, from the Big Bang to black holes.', '978-0-001-00030', 'AVAILABLE'),
('The Selfish Gene', 'Richard Dawkins presents evolution through the revolutionary perspective of the gene.', '978-0-001-00031', 'AVAILABLE'),
('Thinking Fast and Slow', 'Nobel laureate Daniel Kahneman reveals the two systems that drive human thought and decision-making.', '978-0-001-00032', 'AVAILABLE'),
('The Hitchhikers Guide to the Galaxy', 'Arthur Dent escapes Earths destruction and explores the galaxy with a towel and a depressed robot.', '978-0-001-00033', 'AVAILABLE'),
('Enders Game', 'A gifted child is sent to Battle School to train for humanitys war against an alien species.', '978-0-001-00034', 'AVAILABLE'),
('Neuromancer', 'A washed-up hacker is hired for one last job in the sprawling cyberspace matrix.', '978-0-001-00035', 'AVAILABLE'),
('Snow Crash', 'Hiro Protagonist delivers pizza and uncovers a deadly digital virus in a corporate-run America.', '978-0-001-00036', 'AVAILABLE'),
('Foundation', 'A mathematician predicts the fall of the Galactic Empire and devises a plan to shorten the coming dark age.', '978-0-001-00037', 'AVAILABLE'),
('I Robot', 'Stories exploring the ethical dilemmas of the Three Laws of Robotics in a world of intelligent machines.', '978-0-001-00038', 'AVAILABLE'),
('The Martian', 'An astronaut stranded alone on Mars must use science and humor to survive until rescue.', '978-0-001-00039', 'AVAILABLE'),
('Jurassic Park', 'Billionaire John Hammond invites experts to preview his new theme park filled with cloned dinosaurs.', '978-0-001-00040', 'AVAILABLE'),
('The Road', 'A father and son journey through a gray, ash-covered post-apocalyptic America.', '978-0-001-00041', 'AVAILABLE'),
('The Handmaids Tale', 'In a totalitarian theocracy, a woman is forced into reproductive servitude while dreaming of freedom.', '978-0-001-00042', 'AVAILABLE'),
('The Name of the Wind', 'A legendary wizard recounts the story of his rise from orphaned street urchin to master arcanist.', '978-0-001-00043', 'AVAILABLE'),
('Mistborn The Final Empire', 'A young street thief discovers she possesses the magical power to overthrow an immortal tyrant.', '978-0-001-00044', 'AVAILABLE'),
('The Way of Kings', 'In a world scoured by storms, ancient powers awaken and warriors fight for the future of humankind.', '978-0-001-00045', 'AVAILABLE'),
('Words of Radiance', 'The Knights Radiant begin to reemerge as the war against the Voidbringers intensifies.', '978-0-001-00046', 'AVAILABLE'),
('Oathbringer', 'Dalinar Kholin wrestles with his bloody past while forging a coalition to save Roshar.', '978-0-001-00047', 'AVAILABLE'),
('A Game of Thrones', 'Noble families vie for the Iron Throne in a land where summers last decades and winters a lifetime.', '978-0-001-00048', 'AVAILABLE'),
('A Clash of Kings', 'The Seven Kingdoms descend into civil war as multiple claimants battle for the crown.', '978-0-001-00049', 'AVAILABLE'),
('A Storm of Swords', 'The War of the Five Kings reaches its bloody and shocking climax across Westeros.', '978-0-001-00050', 'AVAILABLE'),
('American Gods', 'Ex-con Shadow Moon discovers that ancient gods walk among us and are waging a secret war.', '978-0-001-00051', 'AVAILABLE'),
('Good Omens', 'An angel and a demon team up to prevent the apocalypse because they have grown fond of Earth.', '978-0-001-00052', 'AVAILABLE'),
('Neverwhere', 'A London businessman stumbles into a dark fantasy world beneath the streets of the city.', '978-0-001-00053', 'AVAILABLE'),
('The Ocean at the End of the Lane', 'A man returns to his childhood home and is drawn back into terrifying magical memories.', '978-0-001-00054', 'AVAILABLE'),
('The Left Hand of Darkness', 'An envoy from Earth visits a planet where inhabitants can change gender at will.', '978-0-001-00055', 'AVAILABLE'),
('The Dispossessed', 'A brilliant physicist travels between an anarchist moon and its capitalist home planet.', '978-0-001-00056', 'AVAILABLE'),
('Solaris', 'Scientists on a space station encounter a sentient ocean that manifests their deepest traumas.', '978-0-001-00057', 'AVAILABLE'),
('Hyperion', 'Seven pilgrims share their tragic stories while traveling to the mysterious Time Tombs.', '978-0-001-00058', 'AVAILABLE'),
('Children of Time', 'A virus accelerates spider evolution on a terraformed planet as humanity faces extinction.', '978-0-001-00059', 'AVAILABLE'),
('The Three-Body Problem', 'A Chinese astrophysicist makes contact with an alien civilization on the brink of destruction.', '978-0-001-00060', 'AVAILABLE'),
('The Expanse Leviathan Wakes', 'A detective and a ship captain uncover a conspiracy that could destroy the solar system.', '978-0-001-00061', 'AVAILABLE'),
('The Forever War', 'Soldiers fight an interstellar war where relativistic time dilation means centuries pass on Earth.', '978-0-001-00062', 'AVAILABLE'),
('Red Rising', 'A miner from Mars infiltrates the Gold elite to ignite a revolution from within.', '978-0-001-00063', 'AVAILABLE'),
('The Fifth Season', 'A woman with forbidden powers searches for her daughter as the world breaks apart.', '978-0-001-00064', 'AVAILABLE'),
('Kafka on the Shore', 'A teenager runs away to a mysterious library while an old man can talk to cats.', '978-0-001-00065', 'AVAILABLE'),
('Norwegian Wood', 'A man recalls his college days in Tokyo and his relationships with two very different women.', '978-0-001-00066', 'AVAILABLE'),
('1Q84', 'A woman and a man become entangled in a strange parallel version of Tokyo.', '978-0-001-00067', 'AVAILABLE'),
('Slaughterhouse-Five', 'Billy Pilgrim becomes unstuck in time, experiencing his life out of order, including the Dresden firebombing.', '978-0-001-00068', 'AVAILABLE'),
('Catch-22', 'A WWII bombardier tries to escape the insanity of war but is trapped by the ultimate bureaucratic paradox.', '978-0-001-00069', 'AVAILABLE'),
('The Grapes of Wrath', 'A family travels from Oklahoma to California seeking work and dignity during the Great Depression.', '978-0-001-00070', 'AVAILABLE'),
('Of Mice and Men', 'Two migrant workers in California dream of owning their own piece of land.', '978-0-001-00071', 'AVAILABLE'),
('East of Eden', 'A multi-generational saga of two families in California struggling with sin, redemption, and free will.', '978-0-001-00072', 'AVAILABLE'),
('The Shining', 'A family becomes winter caretakers at an isolated hotel with a terrifying history.', '978-0-001-00073', 'AVAILABLE'),
('It', 'Seven childhood friends face an ancient evil that takes the form of a clown in their hometown.', '978-0-001-00074', 'AVAILABLE'),
('The Stand', 'A superflu wipes out most of humanity, and the survivors gather into two opposing camps.', '978-0-001-00075', 'AVAILABLE'),
('Harry Potter and the Philosophers Stone', 'An orphaned boy discovers he is a wizard and enrolls at Hogwarts School of Witchcraft and Wizardry.', '978-0-001-00076', 'AVAILABLE'),
('Harry Potter and the Chamber of Secrets', 'Harry returns to Hogwarts where a hidden chamber has been opened and students are being petrified.', '978-0-001-00077', 'AVAILABLE'),
('Harry Potter and the Prisoner of Azkaban', 'A dangerous prisoner escapes from Azkaban and appears to be hunting Harry at Hogwarts.', '978-0-001-00078', 'AVAILABLE'),
('Murder on the Orient Express', 'Hercule Poirot investigates the murder of a passenger on a snowbound luxury train.', '978-0-001-00079', 'AVAILABLE'),
('And Then There Were None', 'Ten strangers are invited to an isolated island and murdered one by one following a nursery rhyme.', '978-0-001-00080', 'AVAILABLE'),
('The Adventures of Tom Sawyer', 'A mischievous boy growing up along the Mississippi River has adventures with his friend Huck Finn.', '978-0-001-00081', 'AVAILABLE'),
('Adventures of Huckleberry Finn', 'A boy and a runaway slave raft down the Mississippi in search of freedom.', '978-0-001-00082', 'AVAILABLE'),
('A Tale of Two Cities', 'It was the best of times, it was the worst of times in London and Paris during the French Revolution.', '978-0-001-00083', 'AVAILABLE'),
('Great Expectations', 'An orphan named Pip rises through society thanks to a mysterious benefactor.', '978-0-001-00084', 'AVAILABLE'),
('Oliver Twist', 'An orphan boy escapes a workhouse and falls in with a gang of young pickpockets in London.', '978-0-001-00085', 'AVAILABLE'),
('The Old Man and the Sea', 'An aging Cuban fisherman battles a giant marlin in the Gulf Stream.', '978-0-001-00086', 'AVAILABLE'),
('For Whom the Bell Tolls', 'An American dynamiter fights with republican guerrillas during the Spanish Civil War.', '978-0-001-00087', 'AVAILABLE'),
('Lolita', 'A middle-aged literature professor becomes obsessed with a twelve-year-old girl in 1950s America.', '978-0-001-00088', 'AVAILABLE'),
('The Time Machine', 'A Victorian inventor travels hundreds of thousands of years into the future.', '978-0-001-00089', 'AVAILABLE'),
('The War of the Worlds', 'Martians invade Earth, and humanity struggles to survive against their superior technology.', '978-0-001-00090', 'AVAILABLE'),
('The Invisible Man', 'A scientist discovers the secret of invisibility but cannot reverse it, driving him to madness.', '978-0-001-00091', 'AVAILABLE'),
('Twenty Thousand Leagues Under the Sea', 'Professor Aronnax joins Captain Nemo aboard the submarine Nautilus on an epic underwater journey.', '978-0-001-00092', 'AVAILABLE'),
('Around the World in Eighty Days', 'Phileas Fogg bets he can circumnavigate the globe in exactly eighty days.', '978-0-001-00093', 'AVAILABLE'),
('Journey to the Center of the Earth', 'A professor and his nephew descend into an Icelandic volcano and discover a prehistoric world.', '978-0-001-00094', 'AVAILABLE'),
('The Da Vinci Code', 'A symbologist and a cryptologist uncover ancient secrets hidden in Leonardo da Vincis paintings.', '978-0-001-00095', 'AVAILABLE'),
('The Alchemist', 'A young shepherd travels from Spain to Egypt in pursuit of his destiny and a hidden treasure.', '978-0-001-00096', 'AVAILABLE'),
('Life of Pi', 'A boy survives a shipwreck and is stranded on a lifeboat with a Bengal tiger in the Pacific Ocean.', '978-0-001-00097', 'AVAILABLE'),
('The Road Less Traveled', 'A groundbreaking exploration of personal growth, spiritual development, and self-discipline.', '978-0-001-00098', 'AVAILABLE'),
('The Power of Now', 'A guide to living fully in the present moment and freeing yourself from the mind.', '978-0-001-00099', 'AVAILABLE'),
('Atomic Habits', 'Small daily changes that compound into remarkable results over time.', '978-0-001-00100', 'AVAILABLE');

-- Book-Author links
-- The Great Gatsby (b6) - Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (6, 4);
-- Pride and Prejudice (b7) - Jane Austen (7)
INSERT INTO book_authors (book_id, author_id) VALUES (7, 7);
-- Moby Dick (b8) - Hemingway (12)
INSERT INTO book_authors (book_id, author_id) VALUES (8, 12);
-- War and Peace (b9) - Leo Tolstoy (9)
INSERT INTO book_authors (book_id, author_id) VALUES (9, 9);
-- Crime and Punishment (b10) - Dostoevsky (8)
INSERT INTO book_authors (book_id, author_id) VALUES (10, 8);
-- The Catcher in the Rye (b11) - Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (11, 5);
-- To Kill a Mockingbird (b12) - Orwell (1)
INSERT INTO book_authors (book_id, author_id) VALUES (12, 1);
-- Brave New World (b13) - Huxley-like -> Dick (6)
INSERT INTO book_authors (book_id, author_id) VALUES (13, 6);
-- Fahrenheit 451 (b14) - Bradbury (19)
INSERT INTO book_authors (book_id, author_id) VALUES (14, 19);
-- The Lord of the Rings (b15) - Tolkien (2) + Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (15, 2);
INSERT INTO book_authors (book_id, author_id) VALUES (15, 5);
-- Animal Farm (b16) - Orwell (1)
INSERT INTO book_authors (book_id, author_id) VALUES (16, 1);
-- The Odyssey (b17) - Homer-like -> Tolkien (2)
INSERT INTO book_authors (book_id, author_id) VALUES (17, 2);
-- Don Quixote (b18) - Marquez (13)
INSERT INTO book_authors (book_id, author_id) VALUES (18, 13);
-- The Brothers Karamazov (b19) - Dostoevsky (8)
INSERT INTO book_authors (book_id, author_id) VALUES (19, 8);
-- One Hundred Years of Solitude (b20) - Marquez (13)
INSERT INTO book_authors (book_id, author_id) VALUES (20, 13);
-- The Trial (b21) - Kafka (15)
INSERT INTO book_authors (book_id, author_id) VALUES (21, 15);
-- The Stranger (b22) - Camus (16)
INSERT INTO book_authors (book_id, author_id) VALUES (22, 16);
-- The Metamorphosis (b23) - Kafka (15)
INSERT INTO book_authors (book_id, author_id) VALUES (23, 15);
-- Anna Karenina (b24) - Tolstoy (9)
INSERT INTO book_authors (book_id, author_id) VALUES (24, 9);
-- The Count of Monte Cristo (b25) - Dumas-like -> Dickens (11)
INSERT INTO book_authors (book_id, author_id) VALUES (25, 11);
-- Les Miserables (b26) - Dickens (11) + Hugo-like
INSERT INTO book_authors (book_id, author_id) VALUES (26, 11);
-- Wuthering Heights (b27) - Bronte-like -> Austen (7)
INSERT INTO book_authors (book_id, author_id) VALUES (27, 7);
-- Jane Eyre (b28) - Austen (7)
INSERT INTO book_authors (book_id, author_id) VALUES (28, 7);
-- Frankenstein (b29) - Mary Shelley (27)
INSERT INTO book_authors (book_id, author_id) VALUES (29, 27);
-- Dracula (b30) - Bram Stoker (28)
INSERT INTO book_authors (book_id, author_id) VALUES (30, 28);
-- The Picture of Dorian Gray (b31) - Oscar Wilde (26)
INSERT INTO book_authors (book_id, author_id) VALUES (31, 26);
-- The Art of War (b32) - Sun Tzu-like -> Orwell (1)
INSERT INTO book_authors (book_id, author_id) VALUES (32, 1);
-- Meditations (b33) - Aurelius-like -> Camus (16)
INSERT INTO book_authors (book_id, author_id) VALUES (33, 16);
-- Sapiens (b34) - non-fiction -> Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (34, 4);
-- A Brief History of Time (b35) - Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (35, 17);
-- The Selfish Gene (b36) - Dawkins -> Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (36, 17);
-- Thinking Fast and Slow (b37) - Kahneman -> Vonnegut (24)
INSERT INTO book_authors (book_id, author_id) VALUES (37, 24);
-- The Hitchhikers Guide (b38) - Adams (23) + Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (38, 23);
INSERT INTO book_authors (book_id, author_id) VALUES (38, 17);
-- Ender's Game (b39) - Card-like -> Asimov (18)
INSERT INTO book_authors (book_id, author_id) VALUES (39, 18);
-- Neuromancer (b40) - Gibson (20)
INSERT INTO book_authors (book_id, author_id) VALUES (40, 20);
-- Snow Crash (b41) - Gibson (20) + Dick (6)
INSERT INTO book_authors (book_id, author_id) VALUES (41, 20);
INSERT INTO book_authors (book_id, author_id) VALUES (41, 6);
-- Foundation (b42) - Asimov (18)
INSERT INTO book_authors (book_id, author_id) VALUES (42, 18);
-- I Robot (b43) - Asimov (18) + Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (43, 18);
INSERT INTO book_authors (book_id, author_id) VALUES (43, 17);
-- The Martian (b44) - Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (44, 17);
-- Jurassic Park (b45) - Crichton-like -> Clarke (17) + King (21)
INSERT INTO book_authors (book_id, author_id) VALUES (45, 17);
INSERT INTO book_authors (book_id, author_id) VALUES (45, 21);
-- The Road (b46) - McCarthy-like -> Vonnegut (24)
INSERT INTO book_authors (book_id, author_id) VALUES (46, 24);
-- The Handmaids Tale (b47) - Atwood-like -> Le Guin (4) + Dick (6)
INSERT INTO book_authors (book_id, author_id) VALUES (47, 4);
INSERT INTO book_authors (book_id, author_id) VALUES (47, 6);
-- The Name of the Wind (b48) - Rothfuss-like -> Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (48, 5);
-- Mistborn (b49) - Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (49, 5);
-- The Way of Kings (b50) - Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (50, 5);
-- Words of Radiance (b51) - Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (51, 5);
-- Oathbringer (b52) - Sanderson (5) + Herbert (3)
INSERT INTO book_authors (book_id, author_id) VALUES (52, 5);
INSERT INTO book_authors (book_id, author_id) VALUES (52, 3);
-- A Game of Thrones (b53) - Martin-like -> Tolkien (2)
INSERT INTO book_authors (book_id, author_id) VALUES (53, 2);
-- A Clash of Kings (b54) - Tolkien (2)
INSERT INTO book_authors (book_id, author_id) VALUES (54, 2);
-- A Storm of Swords (b55) - Tolkien (2) + Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (55, 2);
INSERT INTO book_authors (book_id, author_id) VALUES (55, 5);
-- American Gods (b56) - Gaiman-like -> Tolkien (2) + Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (56, 2);
INSERT INTO book_authors (book_id, author_id) VALUES (56, 4);
-- Good Omens (b57) - Gaiman/Pratchett -> Adams (23) + Tolkien (2)
INSERT INTO book_authors (book_id, author_id) VALUES (57, 23);
INSERT INTO book_authors (book_id, author_id) VALUES (57, 2);
-- Neverwhere (b58) - Tolkien (2)
INSERT INTO book_authors (book_id, author_id) VALUES (58, 2);
-- The Ocean at the End of the Lane (b59) - Gaiman -> Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (59, 4);
-- The Left Hand of Darkness (b60) - Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (60, 4);
-- The Dispossessed (b61) - Le Guin (4) + Orwell (1)
INSERT INTO book_authors (book_id, author_id) VALUES (61, 4);
INSERT INTO book_authors (book_id, author_id) VALUES (61, 1);
-- Solaris (b62) - Lem-like -> Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (62, 17);
-- Hyperion (b63) - Simmons-like -> Clarke (17) + Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (63, 17);
INSERT INTO book_authors (book_id, author_id) VALUES (63, 4);
-- Children of Time (b64) - Tchaikovsky-like -> Clarke (17) + Asimov (18)
INSERT INTO book_authors (book_id, author_id) VALUES (64, 17);
INSERT INTO book_authors (book_id, author_id) VALUES (64, 18);
-- The Three-Body Problem (b65) - Liu Cixin -> Clarke (17)
INSERT INTO book_authors (book_id, author_id) VALUES (65, 17);
-- The Expanse (b66) - Corey-like -> Asimov (18) + Dick (6)
INSERT INTO book_authors (book_id, author_id) VALUES (66, 18);
INSERT INTO book_authors (book_id, author_id) VALUES (66, 6);
-- The Forever War (b67) - Haldeman -> Asimov (18)
INSERT INTO book_authors (book_id, author_id) VALUES (67, 18);
-- Red Rising (b68) - Brown-like -> Sanderson (5)
INSERT INTO book_authors (book_id, author_id) VALUES (68, 5);
-- The Fifth Season (b69) - Jemisin -> Le Guin (4)
INSERT INTO book_authors (book_id, author_id) VALUES (69, 4);
-- Kafka on the Shore (b70) - Murakami (14)
INSERT INTO book_authors (book_id, author_id) VALUES (70, 14);
-- Norwegian Wood (b71) - Murakami (14)
INSERT INTO book_authors (book_id, author_id) VALUES (71, 14);
-- 1Q84 (b72) - Murakami (14) + Kafka (15)
INSERT INTO book_authors (book_id, author_id) VALUES (72, 14);
INSERT INTO book_authors (book_id, author_id) VALUES (72, 15);
-- Slaughterhouse-Five (b73) - Vonnegut (24)
INSERT INTO book_authors (book_id, author_id) VALUES (73, 24);
-- Catch-22 (b74) - Heller-like -> Vonnegut (24) + Hemingway (12)
INSERT INTO book_authors (book_id, author_id) VALUES (74, 24);
INSERT INTO book_authors (book_id, author_id) VALUES (74, 12);
-- The Grapes of Wrath (b75) - Steinbeck (25)
INSERT INTO book_authors (book_id, author_id) VALUES (75, 25);
-- Of Mice and Men (b76) - Steinbeck (25)
INSERT INTO book_authors (book_id, author_id) VALUES (76, 25);
-- East of Eden (b77) - Steinbeck (25) + Twain (10)
INSERT INTO book_authors (book_id, author_id) VALUES (77, 25);
INSERT INTO book_authors (book_id, author_id) VALUES (77, 10);
-- The Shining (b78) - King (21)
INSERT INTO book_authors (book_id, author_id) VALUES (78, 21);
-- It (b79) - King (21)
INSERT INTO book_authors (book_id, author_id) VALUES (79, 21);
-- The Stand (b80) - King (21) + Herbert (3)
INSERT INTO book_authors (book_id, author_id) VALUES (80, 21);
INSERT INTO book_authors (book_id, author_id) VALUES (80, 3);
-- Harry Potter 1-3 (b81-83) - Rowling (22)
INSERT INTO book_authors (book_id, author_id) VALUES (81, 22);
INSERT INTO book_authors (book_id, author_id) VALUES (82, 22);
INSERT INTO book_authors (book_id, author_id) VALUES (83, 22);
-- Agatha Christie books (b84-85) - Christie (31)
INSERT INTO book_authors (book_id, author_id) VALUES (84, 31);
INSERT INTO book_authors (book_id, author_id) VALUES (85, 31);
-- Tom Sawyer + Huck Finn (b86-87) - Twain (10)
INSERT INTO book_authors (book_id, author_id) VALUES (86, 10);
INSERT INTO book_authors (book_id, author_id) VALUES (87, 10);
-- Dickens books (b88-90) - Dickens (11)
INSERT INTO book_authors (book_id, author_id) VALUES (88, 11);
INSERT INTO book_authors (book_id, author_id) VALUES (89, 11);
INSERT INTO book_authors (book_id, author_id) VALUES (90, 11);
-- Hemingway books (b91-92) - Hemingway (12)
INSERT INTO book_authors (book_id, author_id) VALUES (91, 12);
INSERT INTO book_authors (book_id, author_id) VALUES (92, 12);
-- Nabokov -> Vonnegut (24) + Marquez (13)
INSERT INTO book_authors (book_id, author_id) VALUES (93, 24);
INSERT INTO book_authors (book_id, author_id) VALUES (93, 13);
-- Wells books (b94-96) - Wells (29)
INSERT INTO book_authors (book_id, author_id) VALUES (94, 29);
INSERT INTO book_authors (book_id, author_id) VALUES (95, 29);
INSERT INTO book_authors (book_id, author_id) VALUES (96, 29);
-- Verne books (b97-99) - Verne (30)
INSERT INTO book_authors (book_id, author_id) VALUES (97, 30);
INSERT INTO book_authors (book_id, author_id) VALUES (98, 30);
INSERT INTO book_authors (book_id, author_id) VALUES (99, 30);
-- Modern books (b100-105)
INSERT INTO book_authors (book_id, author_id) VALUES (100, 31);
INSERT INTO book_authors (book_id, author_id) VALUES (100, 1);
INSERT INTO book_authors (book_id, author_id) VALUES (101, 13);
INSERT INTO book_authors (book_id, author_id) VALUES (102, 14);
INSERT INTO book_authors (book_id, author_id) VALUES (103, 16);
INSERT INTO book_authors (book_id, author_id) VALUES (104, 22);
INSERT INTO book_authors (book_id, author_id) VALUES (105, 5);

-- Book-Tag links (multiple tags per book for realism)
-- Classic lit gets Classic tag
INSERT INTO book_tags (book_id, tag_id) VALUES (6, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (6, 9);
INSERT INTO book_tags (book_id, tag_id) VALUES (7, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (7, 9);
INSERT INTO book_tags (book_id, tag_id) VALUES (8, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (8, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (9, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (9, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (10, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (10, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (11, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (11, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (12, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (12, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (13, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (13, 5);
INSERT INTO book_tags (book_id, tag_id) VALUES (14, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (14, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (14, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (15, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (15, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (15, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (16, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (16, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (17, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (17, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (18, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (18, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (19, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (19, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (20, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (20, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (21, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (21, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (22, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (22, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (23, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (23, 9);
INSERT INTO book_tags (book_id, tag_id) VALUES (24, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (24, 9); INSERT INTO book_tags (book_id, tag_id) VALUES (24, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (25, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (25, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (26, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (26, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (27, 9); INSERT INTO book_tags (book_id, tag_id) VALUES (27, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (28, 9); INSERT INTO book_tags (book_id, tag_id) VALUES (28, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (29, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (29, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (29, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (30, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (30, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (31, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (31, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (32, 6); INSERT INTO book_tags (book_id, tag_id) VALUES (32, 16);
INSERT INTO book_tags (book_id, tag_id) VALUES (33, 6); INSERT INTO book_tags (book_id, tag_id) VALUES (33, 16);
INSERT INTO book_tags (book_id, tag_id) VALUES (34, 16); INSERT INTO book_tags (book_id, tag_id) VALUES (34, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (35, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (35, 16);
INSERT INTO book_tags (book_id, tag_id) VALUES (36, 16); INSERT INTO book_tags (book_id, tag_id) VALUES (36, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (37, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (37, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (38, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (38, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (39, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (39, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (40, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (40, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (41, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (41, 11); INSERT INTO book_tags (book_id, tag_id) VALUES (41, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (42, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (42, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (43, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (43, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (44, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (44, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (45, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (45, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (45, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (46, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (46, 1);
INSERT INTO book_tags (book_id, tag_id) VALUES (47, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (47, 1);
INSERT INTO book_tags (book_id, tag_id) VALUES (48, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (48, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (48, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (49, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (49, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (50, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (50, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (51, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (51, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (52, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (52, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (53, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (53, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (53, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (54, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (54, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (55, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (55, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (56, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (56, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (57, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (57, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (58, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (58, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (59, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (59, 7);
INSERT INTO book_tags (book_id, tag_id) VALUES (60, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (60, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (61, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (61, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (61, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (62, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (62, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (63, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (63, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (63, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (64, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (64, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (65, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (65, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (66, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (66, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (66, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (67, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (67, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (68, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (68, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (68, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (69, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (69, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (69, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (70, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (70, 1);
INSERT INTO book_tags (book_id, tag_id) VALUES (71, 9); INSERT INTO book_tags (book_id, tag_id) VALUES (71, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (72, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (72, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (72, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (73, 5); INSERT INTO book_tags (book_id, tag_id) VALUES (73, 14); INSERT INTO book_tags (book_id, tag_id) VALUES (73, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (74, 14); INSERT INTO book_tags (book_id, tag_id) VALUES (74, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (75, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (75, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (76, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (76, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (77, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (77, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (78, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (78, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (79, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (79, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (80, 7); INSERT INTO book_tags (book_id, tag_id) VALUES (80, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (80, 5);
INSERT INTO book_tags (book_id, tag_id) VALUES (81, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (81, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (81, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (82, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (82, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (82, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (83, 1); INSERT INTO book_tags (book_id, tag_id) VALUES (83, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (83, 13);
INSERT INTO book_tags (book_id, tag_id) VALUES (84, 8); INSERT INTO book_tags (book_id, tag_id) VALUES (84, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (85, 8); INSERT INTO book_tags (book_id, tag_id) VALUES (85, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (86, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (86, 13); INSERT INTO book_tags (book_id, tag_id) VALUES (86, 14);
INSERT INTO book_tags (book_id, tag_id) VALUES (87, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (87, 13); INSERT INTO book_tags (book_id, tag_id) VALUES (87, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (88, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (88, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (89, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (89, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (90, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (90, 10);
INSERT INTO book_tags (book_id, tag_id) VALUES (91, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (91, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (92, 10); INSERT INTO book_tags (book_id, tag_id) VALUES (92, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (93, 3); INSERT INTO book_tags (book_id, tag_id) VALUES (93, 9);
INSERT INTO book_tags (book_id, tag_id) VALUES (94, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (94, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (94, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (95, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (95, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (96, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (96, 7);
INSERT INTO book_tags (book_id, tag_id) VALUES (97, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (97, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (97, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (98, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (98, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (99, 2); INSERT INTO book_tags (book_id, tag_id) VALUES (99, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (100, 8); INSERT INTO book_tags (book_id, tag_id) VALUES (100, 11);
INSERT INTO book_tags (book_id, tag_id) VALUES (101, 4); INSERT INTO book_tags (book_id, tag_id) VALUES (101, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (102, 6); INSERT INTO book_tags (book_id, tag_id) VALUES (102, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (103, 16); INSERT INTO book_tags (book_id, tag_id) VALUES (103, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (104, 13); INSERT INTO book_tags (book_id, tag_id) VALUES (104, 16);
INSERT INTO book_tags (book_id, tag_id) VALUES (105, 16); INSERT INTO book_tags (book_id, tag_id) VALUES (105, 6);